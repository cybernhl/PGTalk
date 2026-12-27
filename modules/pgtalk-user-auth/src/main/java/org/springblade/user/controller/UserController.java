package org.springblade.user.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.user.config.authentication.AuthenticationProperties;
import org.springblade.user.model.UserRealAuthDTO;
import org.springblade.user.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Api(tags = "用户")
@Controller
@RequestMapping(value = "/user", method = {RequestMethod.GET, RequestMethod.POST})
public class UserController {

	@Autowired
	private AuthenticationProperties authenticationProperties;

	@Autowired
	private RestTemplate restTemplate;

	@ApiOperation("自动身份认证")
	@PostMapping("/userAuth")
	@ResponseBody
	public Result<String> userRealAuth(@Valid @RequestBody UserRealAuthDTO userRealAuth) {
		Map<String, Object> header = getHeader();
		Map<String, Object> data = getPayload();
		Map<String, Object> conditionMap = new HashMap<>();
		conditionMap.put("personId", userRealAuth.getPersonId());
		conditionMap.put("applyCode", userRealAuth.getApplyCode());
		conditionMap.put("applyYyymmdd", userRealAuth.getApplyYyymmdd());
		conditionMap.put("issueSiteId", userRealAuth.getIssueSiteId());
		String condition = JSONObject.toJSONString(conditionMap);
		data.put("conditionMap", condition);
		String payload = JSONObject.toJSONString(data);

		String jwt = JwtUtils.createJWT(header, payload);
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.set("Authorization", "Bearer".concat(" ").concat(jwt));
		httpHeaders.set("sris-consumerAdminId", "00000000");
		httpHeaders.set("Content-Type", "application/json");
		HttpEntity<String> httpEntity = null;
		try {
			httpEntity = restTemplate
				.exchange(authenticationProperties.getUrl(), HttpMethod.GET, new HttpEntity<>(null, httpHeaders), String.class);
			log.info("自动身份认证API请求结果: {}", httpEntity);
		} catch (Exception e) {
			log.error(e.getMessage(),e);
			return Result.fail(TipConstant.ID_AUTH_FAILED);
		}

		JSONObject res = JSONObject.parseObject(httpEntity.getBody());
		Integer httpCode = res.getInteger("httpCode");
		if (!httpCode.equals(HttpStatus.OK.value())) {
			return Result.fail(TipConstant.ID_AUTH_FAILED);
		}
		JSONObject responseData = res.getJSONObject("responseData");
		if (responseData.isEmpty()) {
			return Result.fail(TipConstant.ID_AUTH_FAILED);
		}
		Integer checkIdCardApply = responseData.getInteger("checkIdCardApply");
		if (checkIdCardApply == null) {
			return Result.fail(TipConstant.ID_AUTH_FAILED);
		}
		if (checkIdCardApply != 1) {
			return Result.fail(checkIdCardApply,"");
		}
		return Result.success(TipConstant.SUCCESS);
	}

	private Map<String, Object> getHeader() {
		Map<String, Object> header = new HashMap<>();
		header.put("typ", "JWT");
		header.put("alg", "RS256");
		return header;
	}

	private Map<String, Object> getPayload() {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss.SSS");
		LocalDateTime now = LocalDateTime.now();
		Map<String, Object> params = new HashMap<>();
		params.put("orgId", authenticationProperties.getOrgId());
		params.put("apId", authenticationProperties.getApId());
		params.put("userId", authenticationProperties.getUserId());
		params.put("iss", authenticationProperties.getIss());
		params.put("sub", authenticationProperties.getSub());
		params.put("jobId","V2C201");
		params.put("opType","RW");
		params.put("aud", now.format(formatter));
		params.put("iat", now.minusSeconds(180).toEpochSecond(ZoneOffset.of("+8")));
		params.put("exp", now.plusSeconds(180).toEpochSecond(ZoneOffset.of("+8")));
		params.put("jti", IdWorker.get32UUID());
		return params;
	}

	public static void main(String[] args) {
		UserController userRealAuthController = new UserController();
		userRealAuthController.authenticationProperties = new AuthenticationProperties();
		Map<String, Object> header = userRealAuthController.getHeader();
		Map<String, Object> data = userRealAuthController.getPayload();
		Map<String, Object> conditionMap = new HashMap<>();
		conditionMap.put("personId","A128933950" );
		conditionMap.put("applyCode", "3");
		conditionMap.put("applyYyymmdd", "1030121");
		conditionMap.put("issueSiteId", "63000");
		String condition = JSONObject.toJSONString(conditionMap);
		data.put("conditionMap", condition);
		String payload = JSONObject.toJSONString(data);
		System.out.println(payload);

		String jwt = JwtUtils.createJWT(header, payload);
		System.out.println(jwt);

		Jws<Claims> claimsJws = JwtUtils.validateToken(jwt);
		String signature = claimsJws.getSignature();
		Claims body = claimsJws.getBody();

		System.out.println(body);
	}
}
