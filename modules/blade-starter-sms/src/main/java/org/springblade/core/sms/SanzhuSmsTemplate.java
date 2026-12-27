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

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.sms.model.SmsCode;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.sms.props.SmsProperties;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.util.Collection;
import java.util.Map;

import static org.springblade.core.sms.constant.SmsConstant.CAPTCHA_KEY;

/**
 * 三竹短信发送类
 *
 * @author Chill
 */
@AllArgsConstructor
public class SanzhuSmsTemplate implements SmsTemplate {

	private SmsProperties smsProperties;
	private BladeRedis bladeRedis;
	private static final String REQUEST_URL = "https://smsapi.mitake.com.tw/api/mtk/SmSend?CharsetURL=UTF-8";

	@Override
	public SmsResponse sendMessage(SmsData smsData, Collection<String> phones) {
		String templateId = smsProperties.getTemplateId();
		String accessKey = smsProperties.getAccessKey();
		String secretKey = smsProperties.getSecretKey();
		Map<String, String> dataParams = smsData.getParams();
		dataParams.put("signName", smsProperties.getSignName());
		// 三竹短信模板内容替换
		String templateText = PlaceholderUtil.getDefaultResolver().resolveByMap(
			templateId, Kv.create().setAll(dataParams)
		);
		Map<String, Object> params = Maps.newHashMap();
		params.put("username", accessKey);
		params.put("password", secretKey);
		params.put("dstaddr", StringUtil.join(phones));
		params.put("smbody", templateText);
		String result = HttpUtil.post(REQUEST_URL, params);
		if (StringUtil.isNotBlank(result) && (result.contains("statuscode=1") || result.contains("statuscode=0"))) {
			return new SmsResponse(Boolean.TRUE, HttpStatus.OK.value(), "发送成功");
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
