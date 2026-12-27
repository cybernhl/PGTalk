package org.springblade.user.service.impl;

import com.google.common.collect.Maps;
import jodd.util.ArraysUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.enums.VoiceLanguage;
import org.springblade.common.utils.IPWhiteListUtil;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.sms.model.SmsCode;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.RandomType;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.enums.MessageType;
import org.springblade.im.user.enums.SmsSendState;
import org.springblade.im.user.enums.SmsType;
import org.springblade.resource.utils.SmsUtil;
import org.springblade.system.cache.ParamCache;
import org.springblade.user.cache.SmsCacheManager;
import org.springblade.user.config.sms.SmsConfig;
import org.springblade.user.service.IUserSmsRecordService;
import org.springblade.user.service.SmsService;
import org.springblade.user.service.UserService;
import org.springblade.user.utils.CaptchaVerifyUtils;
import org.springblade.user.utils.PhoneUtil;
import org.springblade.user.utils.RegexUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 短信
 *
 * @author Tyd
 * @date 2020-12-03 20:04
 */
@Slf4j
@Service
public class SmsServiceImpl implements SmsService {

	@Autowired
	private UserService userService;

	@Autowired
	private SmsCacheManager smsCacheManager;

	@Autowired
	private CaptchaVerifyUtils captchaVerifyUtils;

	@Autowired
	private Environment environment;

	@Autowired
	private SmsConfig smsConfig;

	@Autowired
	private IUserSmsRecordService userSmsRecordService;

	private boolean isExistsMobile(String mobile){
		ImUser user = userService.findUserByPhone(mobile);
		if(user!=null){
			return true;
		}
		return false;
	}

	/**
	 * 验证滑块
	 *
	 * @author Tyd
	 * @date 2019/5/21 14:17
	 */
	private Result verifySlider(String ticket, String rand, String userIp) {

		if (StringUtils.isBlank(ticket) || StringUtils.isBlank(rand)
				|| StringUtils.isBlank(userIp)) {
			return Result.fail("验证失败！请重试");
		}

		int verifyTicket = captchaVerifyUtils.verifyTicket(ticket, rand, userIp);

		log.error("滑块验证结果：{}",verifyTicket == 1);

		if (verifyTicket == 1) {
			return Result.status(true);
		}

		return Result.fail("验证失败！请重试");
	}

	/**
	 * 是否校验滑块
	 *
	 * @author Tyd
	 * @date 2019/5/21 11:50
	 */
	private boolean checkSlider(int type) {
		SmsType smsType = SmsType.getEnum(type);
		switch (smsType) {
			case 找回密码:
			case 注册:
			case 登录:
				return true;
			default:
				return false;
		}
	}

	@Override
	@RedisLock(value = "SendSmsLock:", param = "#userIp")
	public Result sendSms(String nationalCode, String mobile, int type, String ticket, String rand, String userIp, String messageType) {
		if (Func.isBlank(mobile)) {
			return Result.createFail(TipConstant.MOBILE_EMPTY);
		}
		if (!nationalCode.startsWith("+")) {
			return Result.getResponse(SmsSendState.成功.getCode(), TipConstant.SUCCESS);
		}
		mobile = mobile.replaceFirst("^0*", "");
		if (!RegexUtils.checkNumber(mobile)) {
			return Result.createFail(TipConstant.MOBILE_INCORRECT);
		}
		if (!PhoneUtil.checkPhoneNumber(mobile, Integer.parseInt(nationalCode))) {
			return Result.getResponse(SmsSendState.手機格式不正確.getCode(), TipConstant.MOBILE_INCORRECT);
		}
		if (SmsType.isRegister(type)) {
			boolean existsMobile = isExistsMobile(nationalCode + mobile);
			if (existsMobile) {
				return Result.getResponse(SmsSendState.该号码已被注册.getCode(), TipConstant.MOBILE_EXISTS);
			}
		}
		String prod = "prod";
		String profile = environment.getActiveProfiles()[0];
		// 判断是否需要校验滑块
		boolean isCheckSlider = smsCacheManager.isCheckSlider(nationalCode, mobile);
		if (isCheckSlider && StringUtils.isAllBlank(ticket, rand)) {
			return Result.getResponse(SmsSendState.校验滑块.getCode(), "校验滑块");
		}
		// 只有正式环境校验
		if (isCheckSlider && prod.equals(profile) && !verifySlider(ticket, rand, userIp).isSuccess()) {
			return Result.getResponse(SmsSendState.滑块验证失败.getCode(), TipConstant.SLIDER_CHECK_ERROR);
		}
		//得到验证码,測試環境的驗證碼為 666666
		String validateNum = "666666";
		// 正式环境校验
		//用户只能每天发送数据50条短信
		//得到今天发得短信量
		int limitCount = smsConfig.getCountLimit();
		int num = smsCacheManager.getLimitCount(mobile);
		if(prod.equals(profile)){
			validateNum = StringUtil.random(smsConfig.getLength(), RandomType.INT);
			String smsIpAddressLimit = smsCacheManager.getSmsIpAddressLimit();
			if (Func.isNotBlank(smsIpAddressLimit) && IPWhiteListUtil.checkLoginIP(userIp, smsIpAddressLimit)) {
				return Result.getResponse(SmsSendState.超次.getCode(), TipConstant.SMS_SEND_LIMIT_ERROR);
			}
			// 限制IP，同一IP發送數量超過
			Integer ipAddressSendSmsCount = smsCacheManager.getIpAddressSendSmsCount(userIp);
			if (ipAddressSendSmsCount >= smsConfig.getIpAddressSendSmsCount()) {
				return Result.getResponse(SmsSendState.超次.getCode(), TipConstant.SMS_SEND_LIMIT_ERROR);
			}
			//表示已经达到了限制
			if(num >= limitCount){
				return Result.getResponse(SmsSendState.超次.getCode(), TipConstant.SMS_LIMIT_ERROR);
			}
		}

		// 过期时间 分钟
		long expireDate = smsConfig.getExpireTime();
		//拼接 key,將 驗證碼放到 緩存中
		smsCacheManager.addValidCode(nationalCode, mobile, type, validateNum, expireDate);
		// 需要校验滑块
		smsCacheManager.addCheckSlider(nationalCode, mobile);
		//表示发送短信成功,短信的条数加一
		boolean isEnableOpenVoiceMessage = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启语音短信功能.getCode()), true);
		//如果是測試環境直接返回
		if(!prod.equals(profile)){
			if(!"-1".equals(limitCount)){
				smsCacheManager.addLimitCount(mobile,num);
			}
			// 短信發送成功 更新發送數量
			Long smsCount = smsCacheManager.setIpAddressSendSmsCount(userIp, smsConfig.getSmsIpLimitTime());
			if (smsCount >= smsConfig.getIpAddressSendSmsCount()) {
				smsCacheManager.setSmsIpAddressLimit(userIp);
			}
			if(isEnableOpenVoiceMessage && StringUtils.isNotBlank(messageType) && MessageType.isVoice(Integer.valueOf(messageType))){
				return Result.getResponse(SmsSendState.成功.getCode(), "語音發送成功, 驗證碼為：" + validateNum);
			}
			return Result.getResponse(SmsSendState.成功.getCode(), "短信發送成功, 驗證碼為：" + validateNum);
		}
		boolean flag = sendSms(nationalCode, mobile, validateNum, messageType, type);

		if(flag){
			if(!"-1".equals(limitCount)){
				smsCacheManager.addLimitCount(mobile,num);
			}
			// 短信發送成功 更新發送數量
			Long smsCount = smsCacheManager.setIpAddressSendSmsCount(userIp, smsConfig.getSmsIpLimitTime());
			if (smsCount >= smsConfig.getIpAddressSendSmsCount()) {
				smsCacheManager.setSmsIpAddressLimit(userIp);
			}
			if(isEnableOpenVoiceMessage && StringUtils.isNotBlank(messageType) && MessageType.isVoice(Integer.valueOf(messageType))){
				return Result.getResponse(SmsSendState.成功.getCode(), TipConstant.SEND_CALL_SUCCESS);
			}
			return Result.getResponse(SmsSendState.成功.getCode(), TipConstant.SEND_SMS_SUCCESS);
		}
		if(isEnableOpenVoiceMessage && StringUtils.isNotBlank(messageType) && MessageType.isVoice(Integer.valueOf(messageType))){
			return Result.getResponse(SmsSendState.失败.getCode(), TipConstant.SEND_CALL_ERROR);
		}
		return Result.getResponse(SmsSendState.失败.getCode(), TipConstant.SEND_SMS_ERROR);
	}

	/**
	 * 发送验证码
	 *
	 * @param nationalCode
	 * @param mobile
	 * @param validateNum
	 * @param messageType
	 * @return
	 */
	private boolean sendSms(String nationalCode, String mobile, String validateNum,String messageType, int type) {
		//临时的区号，因为有些通道 不支持有 +
		String tmpNationalCode = nationalCode;
		//去掉 + 号，阿里不支持带加号
		if (StringUtils.isNotBlank(nationalCode) && nationalCode.contains("+")) {
			tmpNationalCode = nationalCode.substring(1);
		}
		//判断是否发送语音
		boolean isEnableOpenVoiceMessage = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启语音短信功能.getCode()), true);
		if(isEnableOpenVoiceMessage && StringUtils.isNotBlank(messageType) && MessageType.isVoice(Integer.valueOf(messageType))){
			return sendSmsByVoice(mobile, tmpNationalCode, validateNum, type);
		}
		SmsCode sendValidate;
		//发送中国短信
		if (StringUtils.isBlank(nationalCode) || "+86".equals(nationalCode)) {
			//阿里通道发送短信
			sendValidate = SmsUtil.sendValidateCode("AliValidateCode", tmpNationalCode.concat(mobile), validateNum);
		} else {
			boolean isEnableSanZhu = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否打開台灣三竹短信平台.getCode()), false);
			boolean isEnableShanYi = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否打開台湾善意短信平台.getCode()), true);
			String phoneTemp;
			if ("886".equals(tmpNationalCode)) {
				phoneTemp = mobile;
			} else {
				phoneTemp = tmpNationalCode + mobile;
			}
			if(isEnableSanZhu){
				sendValidate = SmsUtil.sendValidateCode("SanZhuValidateCode", phoneTemp, validateNum);
			}else if (isEnableShanYi) {
				sendValidate = SmsUtil.sendValidateCode("ShanYiValidateCode", phoneTemp, validateNum);
			} else {
				sendValidate = SmsUtil.sendValidateCode("AliGlobeValidateCode", tmpNationalCode.concat(mobile), validateNum);
			}
		}
		boolean success = sendValidate.isSuccess();
		if (success) {
			userSmsRecordService.saveSmsRecord(nationalCode, mobile, validateNum, MessageType.SMS.getCode(), type);
		}
		return success;
	}

	/**
	 * 发送语音播报短信
	 * @param nationalCode
	 * @return
	 */
	private boolean sendSmsByVoice(String mobile,String nationalCode,String validateNum, int type){
		if(StringUtils.isBlank(nationalCode)){
			nationalCode = "86";
		}
		//得到支持 語音接口的國家
		String voiceCountry = StringUtils.defaultString(ParamCache.getValue(SysConfigEnum.台灣善意短信平台语音支持國家國碼.getCode()), "886、852、65、60、62、66、81、82、1、61");
		String[] country = Func.split(voiceCountry, "、");
		boolean voiceFlag = ArraysUtil.contains(country, nationalCode);
		//表示支持语音
		if(!voiceFlag){
			return false;
		}
		String voicePhone;
		if ("886".equals(nationalCode)) {
			voicePhone = nationalCode + mobile;
		}else{
			voicePhone = "002" + nationalCode +  mobile;
		}
		String language = WebUtil.getHeader("language");
		if (Func.isBlank(language)) {
			language = WebUtil.getParameter("language");
		}
		if(Func.isBlank(language)){
			language = VoiceLanguage.繁体.getLang();
		}
		Map<String, String> params = new HashMap<>();
		params.put("code", validateNum);
		params.put("langId", VoiceLanguage.acquireByCode(language).getValue());

		SmsResponse sendMessage = SmsUtil.sendMessage("ShanYiVoiceValidateCode", params, voicePhone);
		boolean success = sendMessage.isSuccess();
		if (success) {
			userSmsRecordService.saveSmsRecord(nationalCode, mobile, validateNum, MessageType.VOICE.getCode(), type);
		}
		return success;
	}

	@Override
	public boolean equalValidate(String mobile, int type, String validateNum) {
		String mobileKey = smsCacheManager.getMobileKey(mobile, type);
		String num = smsCacheManager.getValidCode(mobileKey);
		if (num != null) {
			if (num.equals(validateNum)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean expiredValidate(String mobile, int type) {
		String mobileKey = smsCacheManager.getMobileKey(mobile, type);
		String num = smsCacheManager.getValidCode(mobileKey);
		if(StringUtil.isBlank(num)){
			return true;
		}
		return false;
	}


	@Override
	public boolean getValidateResultEffectiveFlag(String nationalCode,String mobile, int type) {
		String mobileKey = smsCacheManager.getValidateResultMobileKey(nationalCode,mobile, type);
		String num = smsCacheManager.getValidateResultEffectiveData(mobileKey);
		if (num != null) {
			 return true;
		}
		return false;
	}

	@Override
	public void sendRemittanceNotice() {
		String phones =  ParamCache.getValue(SysConfigEnum.汇款通知用户.getCode());
		if (Func.isBlank(phones)) {
			return;
		}
		boolean isEnableShanYi = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否打開台湾善意短信平台.getCode()), true);
		Map<String, String> params = Maps.newHashMap();
		params.put("number", "1");
		String[] split = Func.split(phones, ",");
		String code;
		if(isEnableShanYi){
			code = "shanyi";
		} else {
			code = "sanzhu";
		}
		for (String phone : split) {
			SmsUtil.sendMessage(code, params, phone);
		}
	}
}
