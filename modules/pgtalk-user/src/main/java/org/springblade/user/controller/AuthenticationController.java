package org.springblade.user.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.config.token.JwtConfig;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.AESUtil;
import org.springblade.common.utils.Result;
import org.springblade.common.utils.UserIdUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserAuths;
import org.springblade.system.cache.ParamCache;
import org.springblade.user.model.dto.LoginDTO;
import org.springblade.user.model.dto.RegisterDTO;
import org.springblade.user.service.LoginService;
import org.springblade.user.service.SmsService;
import org.springblade.user.service.UserAuthsService;
import org.springblade.user.service.UserService;
import org.springblade.user.utils.EmojiFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.Map;

/**
 * 用户认证/密码相关
 *
 * @author Tyd
 * @date 2021/01/06 15:16
 */
@Slf4j
@Controller
@RequestMapping(value = "/loginAuth", method = {RequestMethod.GET, RequestMethod.POST})
@Api(tags = "用户认证密码相关")
public class AuthenticationController {

    @Autowired
    private LoginService loginService;
    @Autowired
    private SmsService smsService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserAuthsService userAuthsService;
	@Autowired
	private JwtConfig jwtConfig;

    @ApiOperation("登錄")
    @RequestMapping("/doLogin")
	@ResponseBody
    public Result doLogin(HttpServletRequest request, LoginDTO loginDTO) {
        String ip = WebUtil.getIP(request);
        return loginService.doLogin(loginDTO.getMobile(), loginDTO.getPwd(), ip, loginDTO.getDevice(), loginDTO.getNationalCode(), loginDTO.getUUID(), loginDTO.getLang());
    }

	/**
	 * 退出登录
	 *
	 * @param userId 用户Id
	 */
	@RequestMapping("/doLogout")
	@ApiOperation("退出登录")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "device", value = "0 ios 1 android 谷歌 2 android 极光", example = "1"),
		@ApiImplicitParam(name = "pushToken", value = "推送token"),
		@ApiImplicitParam(name = "pushType", value = "0 极光 1 谷歌 2 airship 3 阿里云"),
		@ApiImplicitParam(name = "token", value = "登录token"),
	})
	@ResponseBody
	public Result doLogout(@RequestParam(defaultValue = "0") Long userId, @RequestParam(defaultValue = "0") int device, String pushToken, Integer pushType, String token, HttpServletRequest request) {
		if (userId > 0) {
			String headerToken = request.getHeader(jwtConfig.getHeader());
			if (StringUtils.isNotBlank(headerToken)) {
				token = headerToken;
			}
			loginService.doLogout(userId, device, pushToken, pushType,token);
		}
		return Result.createSimpleSuccess("success");
	}

    @RequestMapping("/findPwd")
    @ApiOperation("找回密码")
	@ResponseBody
    public Result findPwd(String mobile, String pwd, String validateNum, String nationalCode) {
		return userService.findPwd(mobile, pwd, validateNum, nationalCode);
    }

    @RequestMapping("/otherLogin")
    @ApiOperation("其他登录")
	@ResponseBody
    public Result otherLogin(HttpServletRequest request,
							 @RequestParam(defaultValue = "") String gender, @RequestParam(defaultValue = "") String openid,
							 @RequestParam(defaultValue = "") String nickname, @RequestParam(defaultValue = "") String figureurl,
							 @RequestParam(defaultValue = "") String type, @RequestParam(defaultValue = "0") Integer device,
							 @RequestParam(defaultValue = "") String token) throws IOException {
        if (type.compareToIgnoreCase("qq") != 0 && type.compareToIgnoreCase("wexin") != 0
                && type.compareToIgnoreCase("weibo") != 0 && type.compareToIgnoreCase("jz") != 0 && type.compareToIgnoreCase("fbs") != 0) {
            return Result.getResponse(2, "暂不支持该平台");
        }
        if (StringUtils.isBlank(openid)) {
            return Result.createFail(TipConstant.PARAMS_EMPTY);
        }
        Map<String, Object> auth = userAuthsService.getUserAuthsInfo(openid, request, device, type);
        if (auth == null) {
            ImUser user = null;
            if (StringUtils.isBlank(token)) {
                user = new ImUser();
                nickname = EmojiFilter.filterEmoji(nickname);
                user.setNickName(nickname);
                if (StringUtils.isNotBlank(figureurl)) {
                    user.setHeadUrl(figureurl);
                } else {
                    user.setHeadUrl(ParamCache.getValue(ParamConstant.DEFAULT_AVATAR));
                }
                user.setSex(gender);
                if (gender.equals("1")) {
                    user.setSex("1");
                } else {
                    user.setSex("0");
                }
                auth = userAuthsService.addUserInfo(user, type, openid, request, device);
                auth.put("mobile", "");
            }
        }
        if (StringUtils.isNotBlank(token)) {
            Long userId = Long.parseLong(UserIdUtil.decrypt(token));
            UserAuths has_auth = userAuthsService.getUserAuth(openid, type);
            if (has_auth.getUserId() != null) {
                // 已经进行认证过的平台关联
                if (has_auth.getUserId().compareTo(userId) != 0) {
					ImUser bind_user = PGTalkUserCache.getImUser(has_auth.getUserId());
                    if (StringUtils.isNotBlank(bind_user.getMobile())) {
                        // 已绑定手机
                        return Result.getResponse(3, "已绑定其他账户");
                    }
                    has_auth.setUserId(userId);
                    userAuthsService.updateById(has_auth);
                }
            } else {
                // 未绑定手机 直接绑定账户
                has_auth.setUserId(userId);
                userAuthsService.updateById(has_auth);
            }
			ImUser user = PGTalkUserCache.getImUser(has_auth.getUserId());
            auth = userAuthsService.getUserAuthsInfo(openid, request, device, type);
            auth.put("mobile", user.getMobile());
        }
        return Result.createSuccessData(auth);
    }

    	/*@Login
	@ApiOperation("刷新token")
	@PostMapping("/refreshToken")
	@ResponseBody
	public Result refreshToken(HttpServletRequest request, @ApiIgnore @LoginUser Long loginUserId,
									 @RequestParam(defaultValue = "0") int device, @RequestParam String UUID, @RequestParam String lang) {
		String ip = WebUtil.getIP(request);
		return loginService.refreshToken(ip, user.getId(), device, UUID, lang);
	}*/

	@ApiOperation("刷新token")
	@PostMapping("/refreshToken")
	@ResponseBody
	public Result refreshToken(HttpServletRequest request, Long userId,
							   @RequestParam(defaultValue = "0") int device, @RequestParam String UUID, @RequestParam String lang) {
		String ip = WebUtil.getIP(request);
		String token = request.getHeader("token");
		if (StringUtils.isBlank(token)) {
			token = request.getParameter("token");
		}
		return loginService.refreshToken(ip, userId, token,  device, UUID, lang);
	}

	@ApiOperation("推荐注册页面")
	@RequestMapping("/register")
	public String register(@RequestParam(value = "referrer") String referrer, ModelMap model) {
		model.put("referrer", referrer);
		model.put("isEnableOpenVoiceMessage", Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启语音短信功能.getCode()), false));
		return "shareRegister";
	}

	@ApiOperation("注册")
    @RequestMapping("/registration")
	@ResponseBody
    public Result register(@Valid RegisterDTO registerDTO) {
		String referrer = registerDTO.getReferrer();
		if (Func.isNotBlank(referrer)) {
			String decrypt;
			try {
				decrypt = AESUtil.decrypt(referrer, AESUtil.PUBLIC_KEY, AESUtil.PUBLIC_IV);
			} catch (Exception e) {
				return Result.createFail(TipConstant.RECOMMEND_USER_NOT_EXIT);
			}
			Long recommendId = Func.isBlank(decrypt) ? 0L : Long.parseLong(decrypt);
			registerDTO.setRecommandUserId(recommendId);
		}
        return loginService.registration(registerDTO.getValidateNum(), registerDTO.getMobile(), registerDTO.getHeadUrl(), registerDTO.getName(), registerDTO.getPwd(), registerDTO.getRecommandUserId(), registerDTO.getNationalCode(), registerDTO.getPayPwd(), registerDTO.getSex());
    }

	@ApiOperation("查询手机号是否已经注册")
	@RequestMapping("/userStatic")
	@ResponseBody
	public Result getUserStatic(HttpServletRequest request ,@Valid RegisterDTO registerDTO) {
		String userIp = WebUtil.getIP(request);
		return loginService.getUserStatic(registerDTO.getMobile(), registerDTO.getNationalCode(),userIp);
	}

	@RequestMapping("/checkValidateNum")
	@ResponseBody
	@ApiOperation("校验注册验证码")
	public Result checkValidateNum(String nationalCode, String mobile,String code) {
		return loginService.checkValidateNum(nationalCode, mobile,code);
	}

	@ApiOperation("新注册")
	@RequestMapping("/registration_new")
	@ResponseBody
	public Result registerNew(@Valid RegisterDTO registerDTO) {
		String referrer = registerDTO.getReferrer();
		if (Func.isNotBlank(referrer)) {
			String decrypt;
			try {
				decrypt = AESUtil.decrypt(referrer, AESUtil.PUBLIC_KEY, AESUtil.PUBLIC_IV);
			} catch (Exception e) {
				return Result.createFail(TipConstant.RECOMMEND_USER_NOT_EXIT);
			}
			Long recommendId = Func.isBlank(decrypt) ? 0L : Long.parseLong(decrypt);
			registerDTO.setRecommendUserId(recommendId);
		}
		return loginService.registerNew( registerDTO.getNationalCode(),registerDTO.getMobile(),registerDTO.getPwd() ,registerDTO.getSex(),registerDTO.getRecommendUserId());
	}
}
