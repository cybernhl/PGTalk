package org.springblade.user.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.utils.JwtUtils;
import org.springblade.common.utils.Result;
import org.springblade.common.utils.UserIdUtil;
import org.springblade.core.tool.utils.Base64Util;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.user.cache.QrCodeCacheManger;
import org.springblade.user.config.server.ServerProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Tyd
 * @date 2020/09/11 10:30
 */
@RestController
@RequestMapping("/loginAuth")
@Api(tags = "扫码登录")
public class QrCodeController {

    @Autowired
    private QrCodeCacheManger qrCodeCacheManger;

    @Autowired
    private JwtUtils jwtUtils;

	@Autowired
	private ServerProperties serverProperties;

    private static final int EXPIRED_TIME = 300;

    @ApiOperation("获取二维码")
    @GetMapping(value = "getLoginCode")
    public Map<String, Object> getLoginCode(@Param("nonceStr") String nonceStr) throws UnsupportedEncodingException {
        String loginCode = Base64Util.encode(nonceStr);
        qrCodeCacheManger.setLoginCode(loginCode);

        String prefix = "e_";
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("loginCode" ,loginCode);
        String message = prefix + JSONObject.toJSONString(jsonObject);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("success", true);
        result.put("data", new HashMap<String, Object>(2) {{
            put("loginCode", message);
            put("expirationTime", EXPIRED_TIME);
        }});
        return result;
    }

    @ApiOperation("查询登录状态")
    @GetMapping("getLoginStatus")
    public Map<String, Object> getLoginStatus(@Param("loginCode") String loginCode) {
        Map<String, Object> result = new HashMap<>();
        if (StringUtils.isBlank(loginCode)) {
            result.put("code", 2);
            result.put("msg", "二维码已过期");
            return result;
        }
        String uuid = qrCodeCacheManger.getLoginCode(loginCode);
        if (StringUtils.isBlank(uuid)) {
            result.put("code", 2);
            result.put("msg", "二维码已过期");
            return result;
        }
        String userIdStr = qrCodeCacheManger.getAuthLogin(loginCode);
        if (StringUtils.isBlank(userIdStr)) {
            result.put("code", 1);
            result.put("msg", "等待授权");
            return result;
        }
        String isScaned = qrCodeCacheManger.getScan(loginCode);
        if (StringUtils.isBlank(isScaned)) {
            result.put("code", 3);
            result.put("msg", "扫码成功");
            return result;
        }
        result.put("code", 0);
        result.put("msg", "授权成功");
        result.put("data", new HashMap<String, Object>() {{
            put("token", UserIdUtil.encrypt(userIdStr));
			put("imServerUrl", serverProperties.getImServiceUrl());
			put("accessToken", jwtUtils.generateToken(userIdStr, DeviceType.WEB));
            put("syncMsgStatus", qrCodeCacheManger.getSyncMsgStatus(userIdStr));
        }});
        qrCodeCacheManger.deleteAuthLogin(loginCode, userIdStr);
        return result;
    }

    @Login
    @ApiOperation("获取过期时间")
    @RequestMapping(value = "queryCodeStatus",method = {RequestMethod.GET,RequestMethod.POST})
    public Result queryCodeStatus(@RequestParam("loginCode") String loginCode) {
        String uuid = qrCodeCacheManger.getLoginCode(loginCode);
        if (StringUtils.isBlank(uuid)) {
            return Result.createFail(TipConstant.ERROR);
        }
        // 是否已经被扫描过
        String isScaned = qrCodeCacheManger.getScan(loginCode);
        if (StringUtils.isNotBlank(isScaned)) {
            Result.createFail(TipConstant.ERROR);
        }
        qrCodeCacheManger.setScan(loginCode);
        return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }
}
