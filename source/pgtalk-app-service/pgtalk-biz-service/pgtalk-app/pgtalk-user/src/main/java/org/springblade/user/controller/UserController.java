package org.springblade.user.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.cache.LanguageCacheManager;
import org.springblade.common.cache.user.UserDoNotDisturbManager;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.vo.AppUserVO;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.friend.feign.IFriendClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.dto.RealAuthDTO;
import org.springblade.im.user.dto.UserIdCardAuthDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserPay;
import org.springblade.im.user.entity.UserRealAuth;
import org.springblade.im.user.entity.UserSetting;
import org.springblade.system.cache.ParamCache;
import org.springblade.user.cache.QrCodeCacheManger;
import org.springblade.user.cache.WebPayCacheManger;
import org.springblade.user.config.authentication.AuthenticationProperties;
import org.springblade.user.model.dto.BankCardDTO;
import org.springblade.user.model.dto.RealAuthBindBankCard;
import org.springblade.user.model.dto.UpdateEmailDTO;
import org.springblade.user.model.dto.UserRealAuthDTO;
import org.springblade.user.model.vo.RealAuthVO;
import org.springblade.user.service.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Api(tags = "用户")
@Controller
@RequestMapping(value = "/user", method = {RequestMethod.GET, RequestMethod.POST})
public class UserController {

	@Autowired
	private QrCodeCacheManger qrCodeCacheManger;

	@Autowired
	private WebPayCacheManger webPayCacheManger;

	@Autowired
	private UserService userService;

	@Autowired
	private UserAlertService alertService;

	@Autowired
	private UserRealAuthService userRealAuthService;

	@Autowired
	private UserSettingService userSettingService;

	@Autowired
	private LanguageCacheManager languageCacheManager;

	@Autowired
	private UserAuthsService userAuthsService;

	@Autowired
	private UserPayService userPayService;

	@Autowired
	private IFriendClient friendClient;

	@Autowired
	private AuthenticationProperties authenticationProperties;
	@Autowired
	private RestTemplate restTemplate;
	@Autowired
	private ISystemNoticeMuteService systemNoticeMuteService;
	@Autowired
	private UserDoNotDisturbManager userDoNotDisturbManager;

	/***
	 * 设置聊天皮肤
	 *
	 * @Title: setMsgSkin
	 * @param loginUserId
	 * @param msgSkin
	 * @param skin
	 * @return
	 * @return ResponseData
	 * @author: LN
	 * @since: 2019年4月8日 上午10:55:44
	 */
	@ApiOperation("设置聊天皮肤")
	@Login
	@RequestMapping("/setMsgSkin")
	@ResponseBody
	public Result setMsgSkin(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "") String msgSkin, @RequestParam(defaultValue = "") String skin) {
		if (loginUserId > 0) {
			if (userSettingService.updateUserSeting(loginUserId, msgSkin, skin) > 0) {
				return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
			}
			return Result.createFail(TipConstant.SETTING_ERROR);
		}
		return Result.createFail(TipConstant.SETTING_ERROR);
	}

	/***
	 * 设置消息提醒
	 *
	 * @Title: setMsgAlert
	 * @param loginUserId
	 * @param content
	 * @param seconds
	 * @return
	 * @return ResponseData
	 * @author: LN
	 * @since: 2019年4月8日 上午10:56:02
	 */
	@ApiOperation("设置消息提醒")
	@ResponseBody
	@Login
	@RequestMapping("/setMsgAlert")
	public Result setMsgAlert(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "") String content,
							  @RequestParam(defaultValue = "0") long seconds) {
		if (loginUserId > 0 && StringUtils.isNotBlank(content) && seconds > 0) {
			if (seconds <= System.currentTimeMillis()) {
				return Result.createFail(TipConstant.ALERT_MAX_LESS_MIN);
			}
			if (alertService.addUserAlert(loginUserId, content, seconds) > 0) {
				return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
			}
			return Result.createFail(TipConstant.SETTING_ERROR);
		}
		return Result.createFail(TipConstant.SETTING_ERROR);
	}

	/***
	 * 设置推荐人
	 *
	 * @Title: setReferrer
	 * @param loginUserId
	 * @param referrerUserId
	 * @return
	 * @return ResponseData
	 * @author: LN
	 * @since: 2019年4月8日 上午10:54:24
	 */
	@ApiOperation("设置推荐人")
	@Login
	@GetMapping("/setReferrer")
	@ResponseBody
	public Result setReferrer(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long referrerUserId) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		return userService.setReferrer(user, referrerUserId);
	}

	/**
	 * 生成推荐分享
	 *
	 * @author Tyd
	 * @date 2020/3/14 14:28
	 */
	@ApiOperation("生成推荐分享")
	@Login
	@RequestMapping("/createRecommendUrl")
	@ResponseBody
	public Result createRecommendUrl(@ApiIgnore @LoginUser Long loginUserId) {
		return userService.createRecommendUrl(loginUserId);
	}

	@Login
	@ApiOperation("设置语言")
	@ResponseBody
	@RequestMapping("/setLanguage")
	public Result setLanguage(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "zh-tc") String lang) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Objects.nonNull(user)) {
			languageCacheManager.setUserLanguage(user.getId().toString(), lang);
			return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
		}
		return Result.createFail(TipConstant.SETTING_ERROR);
	}

	@Login
	@ApiOperation("实名认证并绑定银行卡")
	@ResponseBody
	@PostMapping("/realAuthBindBankCard")
	public Result realAuthBindBankCard(@ApiIgnore @LoginUser Long loginUserId, @RequestBody RealAuthBindBankCard realAuthBindBankCard) {
		if (loginUserId > 0) {
			RealAuthDTO realAuthDTO = realAuthBindBankCard.getRealAuthDTO();
			realAuthDTO.setUserId(loginUserId);
			BankCardDTO userBankCard = realAuthBindBankCard.getUserBankCard();
			userBankCard.setUserId(loginUserId);
			return userRealAuthService.realAuthBindBankCard(realAuthBindBankCard);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 获取实名认证信息
	 *
	 * @param loginUserId
	 * @return
	 */
	@ApiOperation("获取实名认证信息")
	@Login
	@PostMapping("/getUserAuth")
	@ResponseBody
	public Result<RealAuthVO> getUserAuth(@ApiIgnore @LoginUser Long loginUserId) {
		return userRealAuthService.getUserRealAuthInfo(loginUserId);
	}


	@ApiOperation("实名认证")
	@Login
	@PostMapping("/updateAuth")
	@ResponseBody
	public Result updateAuth(@ApiIgnore @LoginUser Long loginUserId, @RequestBody RealAuthDTO realAuthDTO) {
		realAuthDTO.setUserId(loginUserId);
		return userRealAuthService.updateAuth(realAuthDTO);
	}

	@Login
	@ApiOperation("获取个人设置")
	@GetMapping("/getSetting")
	@ResponseBody
	public Result<UserSetting> getSetting(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.createSuccessData(userSettingService.getUserSetting(loginUserId));
	}

	@Login
	@RequestMapping("/getUserInfo")
	@ResponseBody
	@ApiOperation("获取用户信息")
	public Result<Map<String,Object>> getUserInfo (@ApiIgnore @LoginUser Long loginUserId) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		Map<String,Object> data = new HashMap<>();
		UserSetting userSetting = userSettingService.getUserSetting(user.getId());
		AppUserVO userVO = new AppUserVO();
		user.setPwd("");
		user.setSalt("");
		BeanUtils.copyProperties(user, userVO);
		userVO.setName(user.getNickName());
		userVO.setUserSetting(userSetting);
		userVO.setSearchQrcode(userSetting.getSearchQrcode() != null ? userSetting.getSearchQrcode() : 1);
		userVO.setIsRock(userSetting.getIsRock() != null ? userSetting.getIsRock() : 1);
		boolean b = userDoNotDisturbManager.exiUserKey(user.getId());
		if (!b){
			userVO.setIsTurnOnDoNotDisturb(IsEnable.notEnabled.getCode());
			userVO.setTurnOnDoNotDisturbRule("");
		}else {
			userVO.setIsTurnOnDoNotDisturb(IsEnable.enabled.getCode());
			userVO.setTurnOnDoNotDisturbRule(userDoNotDisturbManager.getUserTurnOnDoNotDisturb(user.getId()));
		}

		UserPay payInfo = userPayService.findByUserId(user.getId());
		userAuthsService.getUserOtherStatus(user.getId(), userVO);

		R<Boolean> r = friendClient.checkRecommendActivity(loginUserId,user.getCreateTime());
		boolean showRecommendFriend = false;
		if (r.isSuccess()) {
			showRecommendFriend = r.getData();
		}
		data.put("myInfo", userVO);
		data.put("payInfo", (payInfo != null && StringUtils.isNotBlank(payInfo.getSalt())) ? "true" : "");
		data.put("showRecommendFriend", showRecommendFriend ? 1 : 0);
		data.put("systemNoticeStatus", systemNoticeMuteService.getUserSystemNoticeStatus(user.getId()));
		return Result.data(data);
	}

	@Login
	@PostMapping("/updateEmail")
	@ResponseBody
	@ApiOperation("设定Email")
	public Result<String> updateEmail(@ApiIgnore @LoginUser Long loginUserId, @RequestBody UpdateEmailDTO updateEmailDTO) {
		if (StringUtils.isBlank(updateEmailDTO.getMail()) && StringUtils.isBlank(updateEmailDTO.getPhoneCode())) {
			return Result.error(TipConstant.PARAMS_INCORRECT);
		}
		ImUser user = userService.getById(loginUserId);
		user.setMail(updateEmailDTO.getMail());
		user.setPhoneCode(updateEmailDTO.getPhoneCode());
		boolean success = userService.updateById(user);
		PGTalkUserCache.cleanCacheUser(user.getId());
		if (success) {
			return Result.success(TipConstant.SUCCESS);
		}
		return Result.error(TipConstant.SETTING_ERROR);
	}


	@ApiOperation("获取PGTalk官方賬號")
	@GetMapping("/getPGTalkAccount")
	@ResponseBody
	public Result<List<Map<String, Object>>> getOfficialAccount(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.createSuccessData(userService.getOfficialAccount(loginUserId));
	}

	@Login
	@ApiOperation("授权登录")
	@RequestMapping(value = "/authLogin",method = {RequestMethod.GET,RequestMethod.POST})
	@ResponseBody
	public Result authLogin(@ApiIgnore @LoginUser Long loginUserId, @RequestParam("loginCode") String loginCode, @RequestParam(defaultValue = "0") Integer syncMsgStatus) {
		String uuid = qrCodeCacheManger.getLoginCode(loginCode);
		if (org.apache.commons.lang3.StringUtils.isBlank(uuid)) {
			return Result.createFail(TipConstant.ERROR);
		}
		qrCodeCacheManger.setAuthLogin(loginCode,loginUserId);
		qrCodeCacheManger.setSyncMsgStatus(loginUserId, syncMsgStatus);
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	@Login
	@ApiOperation("授权外部购买")
	@RequestMapping(value = "/webPayAuth",method = {RequestMethod.GET,RequestMethod.POST})
	@ResponseBody
	public Result webPayAuth(@ApiIgnore @LoginUser Long loginUserId, @RequestParam("loginCode") String loginCode) {
		String uuid = webPayCacheManger.getWebPayCode(loginCode);
		if (StringUtils.isBlank(uuid)) {
			return Result.createFail(TipConstant.ERROR);
		}
		String scan = webPayCacheManger.getScan(loginCode);
		if (StringUtils.isNotBlank(scan)) {
			return Result.createFail(TipConstant.ERROR);
		}
		webPayCacheManger.setScan(loginCode);
		webPayCacheManger.setAuthLogin(loginCode,loginUserId);
		String callbackUrl = ParamCache.getValue(SysConfigEnum.WEB购买回调地址.getCode()).concat(loginCode);
		return Result.data(callbackUrl);
	}

	@ApiOperation("自动身份认证")
	@PostMapping("/userAuth")
	@ResponseBody
	public Result<String> userRealAuth(@ApiIgnore @LoginUser Long loginUserId, @Valid @RequestBody UserRealAuthDTO userRealAuth) {
		if (StringUtils.isBlank(userRealAuth.getPersonId()) || userRealAuth.getPersonId().length() != 10 ){
			return Result.createFail("請輸入正確的身分證號");
		}
		userRealAuth.setPersonId(userRealAuth.getPersonId().toUpperCase());
		UserRealAuth loginUserRealAuth = userRealAuthService.getUserRealAuth(loginUserId);
		if (Objects.nonNull(loginUserRealAuth)) {
			if (ReviewStatus.ING.getCode().equals(loginUserRealAuth.getStatus())) {
				return Result.createFail(TipConstant.REVIEWING_NO_SUBMIT);
			}
			if (ReviewStatus.SUCCESS.getCode().equals(loginUserRealAuth.getStatus())) {
				return Result.createFail(TipConstant.REVIEW_SUCCESS_NO_SUBMIT);
			}
		}
		ResponseEntity<Result> resultResponseEntity = null;
		try {
			resultResponseEntity = restTemplate.postForEntity(authenticationProperties.getServerUrl(), userRealAuth, Result.class);
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}

		log.info("自动身份认证:{}", resultResponseEntity);

		int status = 0;
//		int checkIdCardApply = 0;
		if (resultResponseEntity != null){
			if (resultResponseEntity.getStatusCode() == HttpStatus.OK) {
				Result<Object> result = resultResponseEntity.getBody();
				if (result.isSuccess()) {
					status = 1;
				}
			}
//			checkIdCardApply = result.getCode();
		}

		UserIdCardAuthDTO idCardAuthDTO = new UserIdCardAuthDTO();
		idCardAuthDTO.setCardNo(userRealAuth.getPersonId());
		idCardAuthDTO.setRealName(userRealAuth.getRealName());
		idCardAuthDTO.setUserId(loginUserId);
//		idCardAuthDTO.setCardNo(userRealAuth.getPersonId());
		idCardAuthDTO.setFrontUrl(userRealAuth.getFrontUrl());
		userRealAuthService.updateIdCardAuth(idCardAuthDTO,status);

		if (status == 1) {
			return Result.createSimpleSuccess(TipConstant.AUTH_SUCCESS);
		}

//		if (checkIdCardApply == 5) {
//			return Result.createFail("錯誤次數已達3次，今日無法查詢，請明日再查！！");
//		}
//		if (checkIdCardApply == 6) {
//			return Result.createFail("您所查詢的國民身分證字號已停止使用");
//		}
//		if (checkIdCardApply == 7) {
//			return Result.createFail("您所查詢的國民身分證，業依當事人申請登錄掛失");
//		}
//		if (checkIdCardApply == 8) {
//			return Result.createFail("單一使用者出現異常使用情形，暫停使用者權限");
//		}
		return Result.getResponse(2,TipConstant.UNDER_REVIEW);
	}

	@ApiOperation("賬號註銷")
	@PostMapping("/accountLogout")
	@ResponseBody
	public Result accountLogout(@ApiIgnore @LoginUser Long loginUserId,String pwd) {
		return Result.status(userService.accountLogout(loginUserId, pwd));
	}

	@ApiOperation("更新系統通知狀態")
	@PostMapping("/updateSystemNoticeStatus")
	@ResponseBody
	public Result updateSystemNoticeStatus(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Integer noticeType, @RequestParam(defaultValue = "1") Integer receiveTip) {
		return systemNoticeMuteService.updateSystemNoticeStatus(loginUserId, noticeType, receiveTip);
	}
}
