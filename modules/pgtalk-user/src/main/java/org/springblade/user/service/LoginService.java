package org.springblade.user.service;

import org.springblade.common.utils.Result;

/**
 * 登录
 *
 * @author Tyd
 * @date 2020/12/03 11:23
 */
public interface LoginService {

	/**
	 * 登录
	 * @param mobile
	 * @param pwd
	 * @param ip
	 * @param device
	 * @param code
	 * @param UUID
	 * @param lang
	 * @return
	 */
	Result doLogin(String mobile, String pwd, String ip, int device, String code, String UUID, String lang);

	Result refreshToken(String ip, Long userId, String token, int device, String UUID, String lang);

	/**
	 * 刷新token
	 * @param ip
	 * @param userId
	 * @param device
	 * @param UUID
	 * @param lang
	 * @return
	 */
	Result refreshToken(String ip, Long userId, int device, String UUID, String lang, boolean isRefresh);

	/**
	 * 退出登录
	 * @param userId
	 * @param device
	 * @param token
	 */
	void doLogout(Long userId, Integer device, String pushToken, Integer pushType, String token);

	/**
	 * 注册
	 * @param code
	 * @param mobile
	 * @param headUrl
	 * @param nickname
	 * @param password
	 * @param recommandUserId
	 * @param nationalCode
	 * @param payPwd
	 * @return
	 */
	Result registration(String code, String mobile, String headUrl, String nickname, String password, Long recommandUserId, String nationalCode, String payPwd, String sex);

	/**
	 * 得到用户状态，是否注册
	 * @param mobile
	 * @param nationalCode
	 * @return
	 */
	Result getUserStatic(String mobile, String nationalCode,String userIp);

	/**
	 * 检验注册的验证码，并将校验结果放到 redis中
	 * @param nationalCode
	 * @param mobile
	 * @param code
	 * @return
	 */
	Result checkValidateNum(String nationalCode, String mobile,String code);

	/**
	 * 新的注册接口
	 * @param mobile
	 * @param nationalCode
	 * @param password
	 * @param sex
	 * @return
	 */
	Result registerNew(String nationalCode,String mobile, String password,String sex,Long recommendUserId);

}
