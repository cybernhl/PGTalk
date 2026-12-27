/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.core.sms;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.sms.enums.VoiceLanguage;
import org.springblade.core.sms.model.SmsCode;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.sms.props.SmsProperties;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.core.tool.utils.WebUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import javax.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * 善意短信发送类
 *
 * @author Chill
 */
@Slf4j
@AllArgsConstructor
public class ShanyiVoiceSmsTemplate implements SmsTemplate{

	private SmsProperties smsProperties;
	private BladeRedis bladeRedis;
	private static final String REQUEST_URL = "http://api.digicheese.com/OTPv2/calloutOTP";


	@Override
	public SmsResponse sendMessage(SmsData smsData, Collection<String> phones) {
		try{
			String accessKey = smsProperties.getAccessKey();
			String secretKey = smsProperties.getSecretKey();
			String phone = StringUtil.join(phones);
			StringJoiner apiPwSb = new StringJoiner(":");
			apiPwSb.add(accessKey);
			apiPwSb.add(secretKey);
			apiPwSb.add(phone);
			Map<String, String> dataParams = smsData.getParams();
			String code = dataParams.get("code");
			String langId =  dataParams.get("langId");
			if (StringUtil.isBlank(code)) {
				return new SmsResponse(Boolean.FALSE, HttpStatus.INTERNAL_SERVER_ERROR.value(), "語音參數不正確");
			}
			String apiPw = DigestUtil.md5Hex(apiPwSb.toString());
			Map<String, Object> params = new HashMap<>();
			params.put("USERID", accessKey);
			params.put("PASS", apiPw);
			params.put("PHONE", phone);
			params.put("INFOID", code);
			params.put("LANGID", langId);
			String callOutResult = HttpUtil.get(REQUEST_URL, params);
			if(StringUtil.isNotBlank(callOutResult) && callOutResult.contains("status=0") && callOutResult.contains("retstr=OK")){
				return new SmsResponse(Boolean.TRUE, HttpStatus.OK.value(), "发送成功");
			}else{
				log.error("善意短信接入语音返回数据异常:{},手机号:{}", callOutResult , phone);
				return new SmsResponse(Boolean.FALSE, HttpStatus.INTERNAL_SERVER_ERROR.value(), "发送失败");
			}
		}catch (Exception e){
			log.error("善意平台发送短信异常",e);
		}
		return new SmsResponse(Boolean.FALSE, HttpStatus.INTERNAL_SERVER_ERROR.value(), "发送失败");
	}

	@Override
	public SmsCode sendValidate(SmsData smsData, String phone) {
		SmsCode smsCode = new SmsCode();
		boolean temp = sendSingle(smsData, phone);
		if (temp && StringUtil.isNotBlank(smsData.getKey())) {
			String id = StringUtil.randomUUID();
			String value = smsData.getParams().get(smsData.getKey());
			bladeRedis.setEx(cacheKey(phone, id), value, Duration.ofMinutes(30));
			smsCode.setId(id).setValue(value);
		} else {
			smsCode.setSuccess(Boolean.FALSE);
		}
		return smsCode;
	}

	@Override
	public boolean validateMessage(SmsCode smsCode) {
		String id = smsCode.getId();
		String value = smsCode.getValue();
		String phone = smsCode.getPhone();
		String cache = bladeRedis.get(cacheKey(phone, id));
		if (StringUtil.isNotBlank(value) && StringUtil.equalsIgnoreCase(cache, value)) {
			bladeRedis.del(cacheKey(phone, id));
			return true;
		}
		return false;
	}
}
