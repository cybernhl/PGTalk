package org.springblade.user.service;

import org.springblade.common.utils.Result;

public interface SmsService {
    /**
     * 发送验证码
     * @param nationalCode
     * @param mobile
     * @param type
     * @param ticket
     * @param rand
     * @param userIp
     * @return
     */
    Result sendSms(String nationalCode, String mobile, int type, String ticket, String rand, String userIp, String messageType);

    /**
     * 校验
     * @param mobile
     * @param type
     * @param validateNum
     * @return
     */
    boolean equalValidate(String mobile, int type, String validateNum);

	/**
	 * 过期校验 空 返回true 否则返回 false
	 * @param mobile
	 * @param type
	 * @return
	 */
	boolean expiredValidate(String mobile, int type);

	/**
	 * 是否已经校验过验证码
	 * @param nationalCode
	 * @param mobile
	 * @param type
	 * @return
	 */
	boolean getValidateResultEffectiveFlag(String nationalCode,String mobile, int type);

	void sendRemittanceNotice();
}
