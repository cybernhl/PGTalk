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
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.sms.model.SmsCode;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.sms.props.SmsProperties;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Collection;
import java.util.Date;
import java.util.Map;

import static org.springblade.core.sms.constant.SmsConstant.CAPTCHA_KEY;

/**
 * 善意短信发送类
 *
 * @author Chill
 */
@AllArgsConstructor
public class ShanyiSmsTemplate implements SmsTemplate{

	private static final Logger log = LoggerFactory.getLogger(ShanyiSmsTemplate.class);

	public static final String CHARSET = "UTF-8";

	private SmsProperties smsProperties;
	private final BladeRedis bladeRedis;
	private static final String REQUEST_URL = "https://www.super8.com.tw";


	@Override
	public SmsResponse sendMessage(SmsData smsData, Collection<String> phones) {
		try{
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
			String dateTime = sdf.format(new Date());
			String templateId = smsProperties.getTemplateId();
			String apiId = smsProperties.getAccessKey();
			String passWord = smsProperties.getSecretKey();
			Map<String, String> dataParams = smsData.getParams();
			dataParams.put("signName", smsProperties.getSignName());
			String templateText = PlaceholderUtil.getDefaultResolver().resolveByMap(
				templateId, Kv.create().setAll(dataParams)
			);
			String phone = StringUtil.join(phones);
			log.info("善意短信內容加密==={}", templateText);
			StringBuffer apiPwSb = new StringBuffer(apiId).append(":").append(passWord).append(":").append(dateTime);
			String apiPw = DigestUtil.md5Hex(apiPwSb.toString());
			String createJobIdUrl = REQUEST_URL + "/api_smsjob_create.php";
			Map<String, Object> queries = Maps.newHashMap();
			queries.put("APIID", apiId);
			queries.put("APIPW", apiPw);
			queries.put("DATETIME", dateTime);
			queries.put("SMSMESSAGE", templateText);
			String createJobResult = HttpUtil.get(createJobIdUrl, queries);
			String jobId = null;
			if(!StringUtils.isEmpty(createJobResult) && createJobResult.contains("status=10000") && createJobResult.contains("jobid")){
				String[] arrResult = createJobResult.split("&");
				for(String str : arrResult){
					if(str.contains("jobid")){
						jobId = str.substring(str.indexOf("=")+1);
						break;
					}
				}
			}else{
				log.error("建立排程編號返回数据异常"+createJobResult+"手机号为"+phone);
				return new SmsResponse(Boolean.FALSE, HttpStatus.INTERNAL_SERVER_ERROR.value(), "发送失败");
			}
			//传送电话号码 多个电话号码 ,号分割
			apiPwSb = new StringBuffer(apiId).append(":").append(passWord).append(":").append(jobId).append(":").append(phone);
			apiPw = DigestUtil.md5Hex(apiPwSb.toString());
			Map<String, Object> deliverParams = Maps.newHashMap();
			deliverParams.put("APIID", apiId);
			deliverParams.put("APIPW", apiPw);
			deliverParams.put("JOBID", jobId);
			deliverParams.put("PHONE", phone);
			String deliverPhoneUrl = REQUEST_URL + "/api_smsjob_phone.php";
			String deliverResult = HttpUtil.get(deliverPhoneUrl, deliverParams);
			if(StringUtils.isEmpty(deliverResult) || !deliverResult.contains("status=20000")){
				log.error("傳送電話號碼返回数据异常"+deliverResult+"手机号为"+phone);
				return new SmsResponse(Boolean.FALSE, HttpStatus.INTERNAL_SERVER_ERROR.value(), "发送失败");
			}
			apiPwSb = new StringBuffer(apiId).append(":").append(passWord).append(":").append(jobId).append(":").append("commit").append(":").append(dateTime);
			apiPw = DigestUtil.md5Hex(apiPwSb.toString());
			Map<String, Object> executeParams = Maps.newHashMap();
			executeParams.put("APIID", apiId);
			executeParams.put("APIPW", apiPw);
			executeParams.put("JOBID", jobId);
			executeParams.put("JOBCMD", "commit");
			executeParams.put("DATETIME", dateTime);
			String executeJobidUrl = REQUEST_URL + "/api_smsjob_commit.php";
			String executeJobResult = HttpUtil.get(executeJobidUrl, executeParams);
			if(StringUtils.isEmpty(executeJobResult) || !executeJobResult.contains("status=30000")){
				log.error("執行排程返回数据异常"+executeJobResult+"手机号为"+phone);
				return new SmsResponse(Boolean.FALSE, HttpStatus.INTERNAL_SERVER_ERROR.value(), "发送失败");
			}
		}catch (Exception e){
			log.error("善意平台发送短信异常",e);
			return new SmsResponse(Boolean.FALSE, HttpStatus.INTERNAL_SERVER_ERROR.value(), "发送失败");
		}
		return new SmsResponse(Boolean.TRUE, HttpStatus.OK.value(), "发送成功");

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
