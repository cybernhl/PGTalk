package org.springblade.user.service.impl;

import com.alibaba.fastjson.JSON;
import com.dtp.core.thread.DtpExecutor;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.user.TokenCacheManager;
import org.springblade.common.config.token.JwtConfig;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.constant.RedisLockDefaultConstant;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.*;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.core.tool.utils.Exceptions;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.dto.CreateVoiceChatUserDTO;
import org.springblade.im.live.feign.IVoiceClient;
import org.springblade.im.push.dto.PushBindDTO;
import org.springblade.im.push.feign.IPushClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.enums.Sex;
import org.springblade.im.user.enums.SmsType;
import org.springblade.system.cache.ParamCache;
import org.springblade.user.cache.SmsCacheManager;
import org.springblade.user.cache.UserCacheManager;
import org.springblade.user.config.server.ServerProperties;
import org.springblade.user.sender.FanoutSender;
import org.springblade.user.service.*;
import org.springblade.user.utils.MessageFactory;
import org.springblade.user.utils.PhoneUtil;
import org.springblade.user.utils.RegexUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author Tyd
 * @date 2020/12/03 11:25
 */
@Service
@Slf4j
public class LoginServiceImpl implements LoginService {

	@Autowired
	private JwtConfig jwtConfig;
	@Autowired
	private JwtUtils jwtUtils;
	@Autowired
	private RedisLockClient redisLockClient;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private ServerProperties serverProperties;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private UserLoginLogService userLoginLogService;
	@Autowired
	private UserPayService userPayService;
	@Autowired
	private UserService userService;
	@Autowired
	private SmsService smsService;
	@Autowired
	private TokenCacheManager tokenCacheManager;
	@Autowired
	private UserCacheManager userCacheManager;
	@Autowired
	private IPushClient pushClient;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private IVoiceClient voiceClient;
	@Autowired
	private FanoutSender fanoutSender;
	@Autowired
	private UserSettingService userSettingService;
	@Autowired
	private SmsCacheManager smsCacheManager;

	@Override
	@RedisLock(value = "UserLogin:", param = "#mobile")
	public Result doLogin(String mobile, String pwd, String ip, int device, String code, String UUID, String lang) {
		HashMap<String, String> data = new HashMap<String, String>();
		String phone = mobile.replaceFirst("^0*", "");
		log.debug("======准备处理登录======");
		long startTime = System.currentTimeMillis();
		ImUser user = userService.findUserByPhone(code + phone);
		if (Objects.isNull(user)) {
			data.put("info", TipConstant.UNAME_OR_PWD_ERROR);
			return Result.getResponse(2, data);
		}
		Integer status = user.getStatus();
		if (status.equals(0)) {
			data.put("info", TipConstant.ACCOUNT_LOCKED);
			return Result.getResponse(4, data);
		}
		String dbPwd = user.getPwd();
		String salt = user.getSalt();
		if (!PasswordUtil.check(pwd, dbPwd, salt)) {
			data.put("info", TipConstant.UNAME_OR_PWD_ERROR);
			return Result.getResponse(3, data);
		}
		String userIdStr = user.getId().toString();
		// 顶号
		boolean topNumber = otherDriverLogin(userIdStr, UUID, device);
		asyncTaskExecutor.execute(() -> {
			try {
				//登录统计
				userCacheManager.loginCount(userIdStr);
				// 更新缓存
				PGTalkUserCache.updateCacheUser(user);
				// 登录日志
				userLoginLogService.saveLoginLog(Long.parseLong(userIdStr), ip, device);
				fanoutSender.sendLoginMsg(user);
			} catch (Exception e) {
				log.error(e.getMessage(),e);
			}
		});
		data.put("imServerUrl", serverProperties.getImServiceUrl());
		data.put("token", UserIdUtil.encrypt(userIdStr));
		data.put("accessToken", generateAccessToken(userIdStr, topNumber));
		long endTime = System.currentTimeMillis();
		log.debug("登录结束耗时：{}", endTime - startTime);
		return Result.createSuccessData(data);
	}

	/**
	 * 刷新token
	 *
	 * @author Tyd
	 * @date 2020-11-28 14:34
	 */
	@Override
	public Result refreshToken(String ip, Long userId, String token, int device, String UUID, String lang) {
		if (Objects.isNull(userId)) {
			return Result.createSimpleSuccess(601, TipConstant.NO_LOGIN);
		}
		if(StringUtils.isBlank(token)){
			return Result.createSimpleSuccess(601, TipConstant.NO_LOGIN);
		}
		String tokenCache = tokenCacheManager.getAppToken(userId.toString());
		if (StringUtils.isBlank(tokenCache)) {
			return Result.createSimpleSuccess(601, TipConstant.LOGIN_EXPIRED);
		}
		if (!StringUtils.equals(token, tokenCache)) {
			return userLoginLogService.getLastLoginInfo(userId);
		}
		boolean isRefresh = false;
		try {
			jwtUtils.getClaimByToken(token);
		} catch (Exception e) {
			log.error("token解析错误：{}", e.getMessage());
			isRefresh = true;
		}
		return refreshToken(ip, userId, device, UUID, lang, isRefresh);
	}

	@Override
	public Result refreshToken(String ip, Long userId, int device, String UUID, String lang, boolean isRefresh) {
		String userIdStr = userId.toString();
		// 重新数据库获取最新数据
		ImUser user = userService.getById(userId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		String lockName = "UserLogin:" + user.getMobile();
		long waitTime = RedisLockDefaultConstant.WAIT_TIME;
		long leaseTime = RedisLockDefaultConstant.LEASE_TIME;
		TimeUnit timeUnit = RedisLockDefaultConstant.TIMEUNIT;
		LockType lockType = LockType.FAIR;
		try {
			boolean tryLock = redisLockClient.tryLock(lockName, lockType, waitTime, leaseTime, timeUnit);
			if (tryLock) {
				// 更新缓存
				PGTalkUserCache.updateCacheUser(user);
				// 顶号
				boolean topNumber = otherDriverLogin(userIdStr, UUID, device);
				asyncTaskExecutor.execute(() -> {
					try {
						//登录统计
						userCacheManager.loginCount(userIdStr);
						// 登录日志
						userLoginLogService.saveLoginLog(Long.parseLong(userIdStr), ip, device);
					} catch (Exception e) {
						log.error(e.getMessage(),e);
					}
				});
				HashMap<String, String> data = new HashMap<String, String>();
				data.put("imServerUrl", serverProperties.getImServiceUrl());
				data.put("token", UserIdUtil.encrypt(userIdStr));
				if (isRefresh) {
					data.put("accessToken", generateAccessToken(userIdStr, true));
				} else {
					data.put("accessToken", generateAccessToken(userIdStr, topNumber));
				}
				return Result.createSuccessData(data);
			}
		} catch (InterruptedException e) {
			throw Exceptions.unchecked(e);
		} finally {
			redisLockClient.unLock(lockName, lockType);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 生成凭证
	 *
	 * @param topNumber
	 * @param userId
	 * @return
	 */
	private String generateAccessToken(String userId, boolean topNumber) {
		if (topNumber) {
			return jwtUtils.generateToken(userId, DeviceType.MOBILE);
		}
		String token = tokenCacheManager.getAppToken(userId);
		if (StringUtils.isBlank(token)) {
			token = jwtUtils.generateToken(userId,DeviceType.MOBILE);
		} else {
			try {
				Claims claim = jwtUtils.getClaimByToken(token);
				Date date = DateUtils.addDateDays(DateUtils.now(), jwtConfig.getRefreshDay());
				Date expiration = claim.getExpiration();
				if (date.getTime() >= expiration.getTime()) {
					token = jwtUtils.generateToken(userId,DeviceType.MOBILE);
				}
			} catch (Exception e) {
				return jwtUtils.generateToken(userId, DeviceType.MOBILE);
			}
		}
		return token;
	}

	/**
	 * 其他设备
	 *
	 * @param device
	 * @return
	 */
	public Integer otherDevice(Integer device) {
		switch (device) {
			case IMConstants.DEV_ANDROID:
				return IMConstants.DEV_IOS;
			case IMConstants.DEV_IOS:
				return IMConstants.DEV_ANDROID;
			case IMConstants.DEV_WEB:
				return IMConstants.DEV_PC;
			case IMConstants.DEV_PC:
				return IMConstants.DEV_WEB;
			default:
				return 0;
		}
	}

	/**
	 * 顶号
	 *
	 * @param userId
	 * @param uuid
	 * @param device
	 */
	public boolean otherDriverLogin(String userId, String uuid, Integer device) {
		if (!userCacheManager.setUserLoginDeviceInfo(device,userId)) {
			return false;
		}
		// 其他设备
		int otherDevice = otherDevice(device);
		String otherLoginInfo = userCacheManager.getLoginInfo(userId,otherDevice);
		// 只有存在其他设备类型就顶账好
		if (StringUtils.isNotBlank(otherLoginInfo)) {
			// 移除设备
			userCacheManager.deleteLoginInfo(userId,otherDevice);
		} else {
			// 旧设备
			String oldLoginInfo = userCacheManager.getLoginInfo(userId,device);
			if (StringUtils.isBlank(oldLoginInfo)) {
				userCacheManager.addLoginInfo(userId,device,uuid);
				return false;
			}
			if (StringUtils.equalsIgnoreCase(oldLoginInfo, uuid)) {
				return false;
			}
		}
		sendOtherDeviceLoginMessage(userId, uuid, device);
		userCacheManager.addLoginInfo(userId,device,uuid);
		return true;
	}

	/**
	 * 发送其他设备上线消息
	 *
	 * @param uuid
	 * @param device
	 * @param userId
	 */
	private void sendOtherDeviceLoginMessage(String userId, String uuid, Integer device) {
		HashMap<String, Object> content = new HashMap<>();
		content.put("UUID", uuid);
		content.put("device", device);
		content.put("lastLoginTime", DateUtils.now());
		ImMessage message = msgFactory.otherLoginNotice(Long.parseLong(userId), JSON.toJSONString(content), device);
		producerManger.sendForwardAndStoreMsg(message, Long.parseLong(userId));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "UserRegisterLock:", param = "#mobile")
	public Result registration(String code, String mobile, String headUrl, String nickname, String password, Long recommandUserId, String nationalCode, String payPwd, String sex) {

		if (StringUtils.isBlank(nickname)) {
			return Result.createFail(TipConstant.NAME_EMPTY);
		}

		if (StringUtils.isBlank(password)) {
			return Result.createFail(TipConstant.PWD_EMPTY);
		}

		if (!RegexUtils.checkPayPwdBy624(password)) {
			return Result.createFail(TipConstant.SET_PWD_6_24);
		}

		if (StringUtils.isBlank(payPwd)) {
			return Result.createFail(TipConstant.PAY_PWD_EMPTY);
		}

		if (!RegexUtils.checkNumber(mobile)) {
			return Result.createFail(TipConstant.MOBILE_INCORRECT);
		}

		if (!PhoneUtil.checkPhoneNumber(mobile, Integer.parseInt(nationalCode))) {
			return Result.createFail(TipConstant.MOBILE_INCORRECT);
		}

		if (!RegexUtils.checkPayPwdBy624(payPwd)) {
			return Result.createFail(TipConstant.SET_PWD_6_24);
		}

		if (StringUtils.isBlank(code)) {
			return Result.createFail(TipConstant.VALID_CODE_EMPTY);
		}
		mobile = mobile.replaceFirst("^0*", "");
		if (!smsService.equalValidate(nationalCode + mobile, SmsType.注册.getCode(), code)) {
			return Result.createFail(TipConstant.VALID_CODE_INCORRECT);
		}
		ImUser recommendUser = null;
		if (Objects.nonNull(recommandUserId) && recommandUserId > 0) {
			recommendUser = PGTalkUserCache.getImUser(recommandUserId);
			if (Objects.isNull(recommendUser)) {
				return Result.createFail(TipConstant.RECOMMEND_USER_NOT_EXIT);
			}
		}

		String phone = nationalCode + mobile;
		ImUser userByPhone = userService.findUserByPhone(phone);
		if (userByPhone != null) {
			return Result.createFail(TipConstant.MOBILE_EXISTS);
		} else {

			if (StringUtils.isBlank(headUrl)) {
				headUrl = ParamCache.getValue(ParamConstant.DEFAULT_AVATAR);
			}

			String nickName = StringUtils
				.replace(nickname, "\n", "")
				.replace("\"","")
				.replace("\\","");

			String salt = PasswordUtil.getSalt();

			ImUser user = new ImUser();
			user.setIsAuth(0);
			user.setStatus(1);
			user.setNeedAuth(1);
			user.setIsOnline(0);
			if (StringUtils.isBlank(sex)) {
				sex = Sex.NONE.getValue() + "";
			}
			user.setSex(sex);
			user.setName(nickName);
			user.setMobile(phone);
			user.setSearchMobile(1);
			user.setHeadUrl(headUrl);
			user.setNewNotification(1);
			user.setNickName(nickName);
			user.setSalt(salt);
			user.setIsBusiness(0);
			user.setContryCode(nationalCode);
			user.setPwd(PasswordUtil.encrypt(DigestUtil.md5Hex(password), salt));
			user.setCreateTime(System.currentTimeMillis());
			user.setUserName(mobile);
			if (Objects.nonNull(recommendUser)) {
				user.setRecommandUserId(recommendUser.getId());
			} else {
				user.setRecommandUserId(0L);
			}
			userService.save(user);
			// 初始化资金
			financeClient.getBalance(user.getId());
			// 初始化用戶设置
			userSettingService.saveUserSetting(user.getId());
			// 设置支付密码
			userPayService.setPayPwd(user.getId(), DigestUtil.md5Hex(payPwd));
			// 发送注册事件
			fanoutSender.sendRegisterMsg(user);
			if (Objects.nonNull(recommendUser)) {
				// 发送推荐事件
				fanoutSender.sendRecommendMsg(user);
			}
			String userIdStr = user.getId().toString();
			HashMap<String, String> data = new HashMap<>();
			data.put("imServerUrl", serverProperties.getImServiceUrl());
			data.put("token", UserIdUtil.encrypt(userIdStr));
			data.put("accessToken", generateAccessToken(userIdStr, false));
			return Result.createSuccessData(data);
		}
	}

	@Override
	public Result getUserStatic(String mobile, String nationalCode,String userIp) {
		if (!RegexUtils.checkNumber(mobile)) {
			return Result.createFail(TipConstant.MOBILE_INCORRECT);
		}
		mobile = mobile.replaceFirst("^0*", "");
		String phone = nationalCode + mobile;
		ImUser userByPhone = userService.findUserByPhone(phone);
		HashMap<String, Object> data = new HashMap<>();
		data.put("flag",true);
		if(Func.isEmpty(userByPhone)){
			if (!PhoneUtil.checkPhoneNumber(mobile, Integer.parseInt(nationalCode))) {
				return Result.createFail(TipConstant.MOBILE_INCORRECT);
			}
			data.put("flag",false);
			//发送注册验证码
			//return smsService.sendSms(nationalCode, mobile, SmsType.注册.getCode(), "", "", userIp, "0");
		}
		return Result.createSuccessData(data);
	}

	/**
	 * 检验新注册流程的验证码，并将结果验证通过的结果放到redis中
	 * @param nationalCode
	 * @param mobile
	 * @param code
	 * @return
	 */
	@Override
	public Result checkValidateNum(String nationalCode, String mobile, String code) {
		if (StringUtils.isBlank(code)) {
			return Result.createFail(TipConstant.VALID_CODE_EMPTY);
		}
		mobile = mobile.replaceFirst("^0*", "");

		if(smsService.expiredValidate(nationalCode + mobile, SmsType.注册.getCode())){
			return Result.createFail(TipConstant.VALID_CODE_EXPIRED);
		} else if(!smsService.equalValidate(nationalCode + mobile, SmsType.注册.getCode(), code)) {
			return Result.createFail(TipConstant.VALID_CODE_INCORRECT);
		}
		//设置redis
		smsCacheManager.setValidateResultEffectiveTime(nationalCode,mobile, SmsType.注册.getCode(), code, 24*60);
		return Result.status(true);
	}

	/**
	 * 新的注册流程
	 * @param mobile
	 * @param nationalCode
	 * @param password
	 * @param sex
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "UserRegisterLock:", param = "#mobile")
	public Result registerNew(String nationalCode,String mobile,  String password, String sex,Long recommendUserId) {
		if (StringUtils.isBlank(password)) {
			return Result.createFail(TipConstant.PWD_EMPTY);
		}

		if (!RegexUtils.checkPayPwdBy624(password)) {
			return Result.createFail(TipConstant.SET_PWD_6_24);
		}

		if (!RegexUtils.checkNumber(mobile)) {
			return Result.createFail(TipConstant.MOBILE_INCORRECT);
		}

		if (!PhoneUtil.checkPhoneNumber(mobile, Integer.parseInt(nationalCode))) {
			return Result.createFail(TipConstant.MOBILE_INCORRECT);
		}

		mobile = mobile.replaceFirst("^0*", "");
		if (!smsService.getValidateResultEffectiveFlag(nationalCode ,mobile, SmsType.注册.getCode())) {
			return Result.createFail(TipConstant.VALID_CODE_EXPIRED);
		}
		//判断 推荐人是否存在
		ImUser recommendUser = null;
		if (Objects.nonNull(recommendUserId) && recommendUserId > 0) {
			recommendUser = PGTalkUserCache.getImUser(recommendUserId);
			if (Objects.isNull(recommendUser)) {
				return Result.createFail(TipConstant.RECOMMEND_USER_NOT_EXIT);
			}
		}

		//重新确定是否已经注册
		String phone = nationalCode + mobile;
		ImUser userByPhone = userService.findUserByPhone(phone);
		if (userByPhone != null) {
			return Result.createFail(TipConstant.MOBILE_EXISTS);
		} else {
			String salt = PasswordUtil.getSalt();

			ImUser user = new ImUser();
			user.setHeadUrl(ParamCache.getValue(ParamConstant.DEFAULT_AVATAR));
			user.setIsAuth(0);
			user.setStatus(1);
			user.setNeedAuth(1);
			user.setIsOnline(0);
			if (StringUtils.isBlank(sex)) {
				sex = Sex.NONE.getValue() + "";
			}
			user.setSex(sex);
			user.setMobile(phone);
			user.setSearchMobile(1);
			user.setNewNotification(1);
			user.setSalt(salt);
			user.setIsBusiness(0);
			user.setContryCode(nationalCode);
			user.setPwd(PasswordUtil.encrypt(DigestUtil.md5Hex(password), salt));
			user.setCreateTime(System.currentTimeMillis());
			user.setUserName(mobile);
			if (Objects.nonNull(recommendUser)) {
				user.setRecommandUserId(recommendUser.getId());
			} else {
				user.setRecommandUserId(0L);
			}
			userService.save(user);
			//初始化昵称
			String nickName = "PGTalk" + user.getId();
			user.setNickName(nickName);
			user.setName(nickName);
			userService.updateById(user);
			//再次更新
			// 初始化资金
			financeClient.getBalance(user.getId());
			// 初始化用戶设置
			userSettingService.saveUserSetting(user.getId());
			// 发送注册事件
			fanoutSender.sendRegisterMsg(user);
			if (Objects.nonNull(recommendUser)) {
				// 发送推荐事件
				fanoutSender.sendRecommendMsg(user);
			}
			String userIdStr = user.getId().toString();
			HashMap<String, String> data = new HashMap<>();
			data.put("imServerUrl", serverProperties.getImServiceUrl());
			data.put("token", UserIdUtil.encrypt(userIdStr));
			data.put("accessToken", generateAccessToken(userIdStr, false));
			return Result.createSuccessData(data);
		}

	}

	/**
	 * 后置处理
	 *
	 * @param user
	 * @param recommendUser
	 */
	private void afterUser(ImUser user, ImUser recommendUser) {
		// 注册解耦
		asyncTaskExecutor.execute(() -> {
			String lockName = "RegisterUser:" + user.getId();
			long waitTime = RedisLockDefaultConstant.WAIT_TIME;
			long leaseTime = RedisLockDefaultConstant.LEASE_TIME;
			TimeUnit timeUnit = RedisLockDefaultConstant.TIMEUNIT;
			LockType lockType = LockType.FAIR;
			try {
				boolean tryLock = redisLockClient.tryLock(lockName, lockType, waitTime, leaseTime, timeUnit);
				if (tryLock) {
					// 创建声聊账号
					voiceClient.createVoiceChatUser(new CreateVoiceChatUserDTO().setUserId(user.getId()));
					// 注册赠送
					log.info("=====用户:{}执行注册赠送====", user.getId());
//					activityConsumerClient.processRegisterActivity(user.getId(), user.getMobile(), user.getRecommandUserId(), null);
					if (Objects.nonNull(recommendUser)) {
						// 累計推送人數
						log.info("=====用户:{}累計推送人數====", user.getId());
//						activityConsumerClient.handlingRecommendNum(recommendUser.getId(), user.getCreateTime());
//						activityConsumerClient.createPopularizeRecords(recommendUser.getId(),user.getId());
					}
				}
			} catch (InterruptedException e) {
				log.error("注册后置处理异常:" + e.getMessage(),e);
				throw Exceptions.unchecked(e);
			} finally {
				redisLockClient.unLock(lockName, lockType);
			}
		});
	}

	@Override
	public void doLogout(Long userId, Integer device, String pushToken, Integer pushType, String token) {
		PushBindDTO pushBindDTO = new PushBindDTO();
		pushBindDTO.setUserId(userId);
		pushBindDTO.setPushToken(pushToken);
		pushBindDTO.setPushType(pushType);
		pushBindDTO.setDevice(device);
		pushClient.unBind(pushBindDTO);

		asyncTaskExecutor.execute(new Runnable() {
			@Override
			public void run() {
				String appToken = tokenCacheManager.getAppToken(String.valueOf(userId));
				log.info("appToken: {}, loginToken: {}", appToken, token);
				if (StringUtils.isBlank(appToken) || appToken.equals(token)) {
					fanoutSender.sendLogoutMsg(userId);
//					voiceClient.updateChatStatus(userId, ChatStatus.OFFLINE);
				}
			}
		});
	}

}
