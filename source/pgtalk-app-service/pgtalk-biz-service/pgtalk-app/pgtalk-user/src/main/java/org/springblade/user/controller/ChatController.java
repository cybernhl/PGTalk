package org.springblade.user.controller;

import com.dtp.core.thread.DtpExecutor;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.cache.user.UserDoNotDisturbManager;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.model.MongoPage;
import org.springblade.common.model.vo.AppUserSettingVO;
import org.springblade.common.model.vo.AppUserVO;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.feed.feign.IFeedClient;
import org.springblade.im.friend.feign.IFriendClient;
import org.springblade.im.group.feign.IGroupClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.*;
import org.springblade.im.user.enums.SmsType;
import org.springblade.mongo.model.document.MessageObject;
import org.springblade.user.cache.UserSettingCacheManager;
import org.springblade.user.model.dto.UserProfileDTO;
import org.springblade.user.model.vo.GifVO;
import org.springblade.user.service.*;
import org.springblade.user.service.impl.MessageStoreService;
import org.springblade.user.utils.MessageFactory;
import org.springblade.user.utils.PhoneUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

@Slf4j
@RestController
@RequestMapping(value = "/chat", method = {RequestMethod.GET, RequestMethod.POST})
@Api(tags = "消息好友群组相关")
public class ChatController {

	@Autowired
	private CommonService commonService;
	@Autowired
	private SmsService smsService;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private UserAuthsService userAuthsService;
	@Autowired
	private MessageStoreService msgStoreService;
	@Autowired
	private UserPayService userPayService;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private UserService userService;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private UserSettingService userSettingService;
	@Autowired
	private TopService topService;
	@Autowired
	private UserContactService userContactService;
	@Autowired
	private IFeedClient feedClient;
	@Autowired
	private IFriendClient friendClient;
	@Autowired
	private IGroupClient groupClient;
	@Autowired
	private EmoticonsService emoticonsService;
	@Autowired
	private ISystemNoticeMuteService systemNoticeMuteService;
	@Autowired
	private UserDoNotDisturbManager userDoNotDisturbManager;
	@Autowired
	private UserSettingCacheManager userSettingCacheManager;

	@Login
	@RequestMapping("/updatePrivateSetting")
	@ResponseBody
	@ApiOperation("个人设置")
	public Result updatePrivateSetting(Integer needAuth, Integer newNotification, Integer searchMobile, Long userId, @RequestParam(defaultValue = "") String searchQrcode) {
		ImUser setting = PGTalkUserCache.getImUser(userId);
		if (Func.isNotEmpty(needAuth)) {
			setting.setNeedAuth(needAuth);
		}
		if (Func.isNotEmpty(newNotification)) {
			setting.setNewNotification(newNotification);
		}
		if (Func.isNotEmpty(searchMobile)) {
			setting.setSearchMobile(searchMobile);
		}
		userService.updateById(setting);
		PGTalkUserCache.cleanCacheUser(userId);
		if (StringUtils.isNotBlank(searchQrcode)) {
			userSettingService.updateSearchQrcode(userId, Integer.parseInt(searchQrcode));
		}
		return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
	}

	@Login
	@RequestMapping("/updateHead")
	@ResponseBody
	@ApiOperation("更新头像")
	public Result updateHead(@ApiIgnore @LoginUser Long loginUserId, String headUrl, @RequestParam(defaultValue = "0") int device) {
		try {
			ImUser user = userService.getById(loginUserId);
			if (user == null) {
				return Result.createFail(TipConstant.ERROR);
			}
			user.setHeadUrl(headUrl);
			userService.updateById(user);
			PGTalkUserCache.cleanCacheUser(loginUserId);
			feedClient.updateFeed(loginUserId, "", headUrl);
			groupClient.updateGroupMemberCacheByUserId(loginUserId);


			// 通知自己头像更新
			ImMessage msg = msgFactory.userModifyProfileNotice(loginUserId, loginUserId, user);
			if (device > 0) {
				msg.setDevType(device);
			}
			producerManger.sendForwardAndStoreMsg(msg, loginUserId);
			return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
		} catch (Exception e) {
			e.printStackTrace();
			return Result.createFail(TipConstant.ERROR);
		}
	}

	@RequestMapping("/getValidateNum")
	@ResponseBody
	@ApiOperation("获取验证码")
	public Result getValidateNum(HttpServletRequest request, HttpServletResponse response, String nationalCode, String mobile, int type, String ticket, String rand, String messageType) {
		String userIp = WebUtil.getIP(request);
		return smsService.sendSms(nationalCode, mobile, type, ticket, rand, userIp, messageType);
	}

	@Login
	@RequestMapping("/queryUser")
	@ResponseBody
	@ApiOperation("查询用户")
	public Result queryUser(String mobile,
							String userId, String nationalCode) {
		List<Map<String, Object>> list = userService.getUserList(userId, mobile, nationalCode);
		return Result.createSimpleSuccess(list);
	}

	@Login
	@RequestMapping("/setTop")
	@ResponseBody
	@ApiOperation("置顶聊天")
	public Result setTop(long destId, long userId, int destType) {
		if (destType > 0 && userId > 0 && destId > 0) {
			topService.deleteTop(userId, destId, destType);
			topService.addTop(userId, destId, destType);
		}
		return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
	}

	@Login
	@RequestMapping("/cancleTop")
	@ResponseBody
	@ApiOperation("取消置顶")
	public Result cancleTop(long destId, long userId, int destType) {
		if (destType > 0 && userId > 0 && destId > 0) {
			topService.deleteTop(userId, destId, destType);
		}
		return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
	}


	@Login
	@RequestMapping("/updateProfile")
	@ResponseBody
	@ApiOperation("修改个人资料")
	public Result updateProfile(@ApiIgnore @LoginUser Long loginUserId, UserProfileDTO userProfileDTO) {
		String userId = loginUserId.toString();
		ImUser user = userService.getById(loginUserId);
		ImUser imUser = userService.updateProfile(userId,
			userProfileDTO.getNickName(), userProfileDTO.getCity(), userProfileDTO.getProvince(), userProfileDTO.getName(), userProfileDTO.getSign(), userProfileDTO.getSex(), userProfileDTO.getDistrict(), userProfileDTO.getMail(), userProfileDTO.getPhoneCode());
		if (imUser != null) {
			imUser.setPwd("");
			imUser.setSalt("");
			asyncTaskExecutor.execute(() -> {
				if (StringUtils.isNotBlank(userProfileDTO.getName()) && !user.getNickName().equals(userProfileDTO.getName())) {
					// 更新群资料
					try {
						groupClient.updateGroupMemberCacheByUserId(imUser.getId());
					} catch (IOException e) {
						log.error(e.getMessage(), e);
					}
				}
				// 通知自己资料更新
				ImMessage msg = msgFactory.userModifyProfileNotice(imUser.getId(), imUser.getId(), imUser);
				if (userProfileDTO.getDevice() > 0) {
					msg.setDevType(userProfileDTO.getDevice());
				}
				producerManger.sendForwardAndStoreMsg(msg, imUser.getId(), IMConstants.MSG_FROM_GROUP);
			});
			return Result.createSuccessData(imUser);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/ready")
	@ResponseBody
	@ApiOperation("初始化数据")
	public Result ready(@ApiIgnore @LoginUser Long loginUserId) throws ExecutionException, InterruptedException {
		log.info("======准备初始化数据======");
		long startTime = System.currentTimeMillis();
		ImUser my = PGTalkUserCache.getImUser(loginUserId);
		if (my != null) {
			my.setPwd("");
		} else {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		Future<Map<String, Object>> future = asyncTaskExecutor.submit(() -> {
			HashMap<String, Object> data = new HashMap<String, Object>();
			try {
				long startTime1 = System.currentTimeMillis();
				UserSetting userSetting = userSettingService.getUserSetting(loginUserId);
				AppUserVO userVO = new AppUserVO();
				BeanUtils.copyProperties(my, userVO);
				userVO.setName(my.getNickName());
				userVO.setUserSetting(userSetting);
				userVO.setSearchQrcode(userSetting.getSearchQrcode() != null ? userSetting.getSearchQrcode() : 1);
				userVO.setIsRock(userSetting.getIsRock() != null ? userSetting.getIsRock() : 1);
				userAuthsService.getUserOtherStatus(loginUserId, userVO);
				data.put("myInfo", userVO);
				data.put("topList", topService.getTopList(loginUserId));
				data.put("friendsInfo", friendClient.getFriendList(loginUserId));
				data.put("groupsInfo", groupClient.getGroupsInfo(loginUserId));
				data.put("friends", friendClient.getUserFriends(loginUserId));
				data.put("officialAccount", userService.getOfficialAccount(loginUserId));
				UserPay payInfo = userPayService.findByUserId(loginUserId);
				data.put("payInfo", (payInfo != null && StringUtils.isNotBlank(payInfo.getSalt())) ? "true" : "");
				data.put("systemNoticeStatus", systemNoticeMuteService.getUserSystemNoticeStatus(loginUserId));
				log.info("初始化自己,好友,群组数据===={}", System.currentTimeMillis() - startTime1);
			} catch (Exception e) {
				log.error(e.getMessage(), e);
			}
			return data;
		});
		Future<Map<String, Object>> recommendFuture = asyncTaskExecutor.submit(() -> {
			HashMap<String, Object> data = new HashMap<String, Object>();
			try {
				boolean showRecommendFriend = friendClient.checkRecommendActivity(my.getId(), my.getCreateTime()).getData();
				data.put("showRecommendFriend", showRecommendFriend ? 1 : 0);
			} catch (Exception e) {
				log.error(e.getMessage(), e);
			}
			return data;
		});

		Map<String, Object> data = future.get();
		Map<String, Object> recommendData = recommendFuture.get();
		Map<String, Object> responseData = new HashMap<>(data);
		responseData.putAll(recommendData);

		long endTime = System.currentTimeMillis();
		log.info("准备数据查询结束耗时：{}", endTime - startTime);
		return Result.createSuccessData(responseData);
	}

	@Login
	@RequestMapping("/inviteContact")
	@ResponseBody
	@ApiOperation("邀请联系人")
	public Result inviteContact(@ApiIgnore @LoginUser Long loginUserId,
								@RequestParam(defaultValue = "") String contact) throws IOException {
		HashMap<String, Object> data = new HashMap<>();
		if (contact == null || StringUtils.isBlank(contact)) {
			data.put("info", userContactService.myContact(loginUserId));
			return Result.createSuccessData(data);
		}
		userContactService.importContact(loginUserId, contact);
		data.put("info", userContactService.myContact(loginUserId));
		return Result.createSuccessData(data);
	}


	@ApiOperation("绑定FcmToken")
	@Login
	@RequestMapping("/bindFmcToken")
	@ResponseBody
	@ApiImplicitParams({
		@ApiImplicitParam(name = "device", value = "0 ios 1 android", example = "1"),
		@ApiImplicitParam(name = "token", value = "推送token"),
		@ApiImplicitParam(name = "otherToken", value = "其他token"),
		@ApiImplicitParam(name = "pushType", value = "0 极光 1 谷歌 2 airship 3 阿里云"),
	})
	public Result bindFmcToken(@ApiIgnore @LoginUser Long loginUserId, String token, String otherToken, int device, Integer pushType) {
		// device 0 ios 1 android 谷歌 2 android 极光
		if (loginUserId > 0 && (device == 0 || device == 1 || device == 2)) {
			if (commonService.bindFcmDevice(loginUserId, token, otherToken, device, pushType)) {
				return Result.createSimpleSuccess(TipConstant.BIND_SUCCESS);
			}
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@ApiOperation("绑定VoipToken")
	@Login
	@RequestMapping("/bindVoipToken")
	@ResponseBody
	public Result bindVoipToken(@ApiIgnore @LoginUser Long loginUserId, String voipToken) {
		return commonService.bindVoipDevice(loginUserId, voipToken);
	}

	@Login
	@RequestMapping("/updateMobile")
	@ResponseBody
	@ApiOperation("修改手机号")
	public Result updateMobile(@ApiIgnore @LoginUser Long loginUserId, @RequestParam String nationalCode, @RequestParam String mobile, @RequestParam String validateNum) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (user == null) {
			return Result.getResponse(1, TipConstant.USER_NOT_EXIT);
		}
		if (StringUtils.isBlank(mobile)) {
			return Result.getResponse(2, TipConstant.MOBILE_EMPTY);
		}
		mobile = mobile.replaceFirst("^0*", "");
		String phone = nationalCode + mobile;
		if (!PhoneUtil.checkPhoneNumber(mobile, Integer.parseInt(nationalCode.replace("+", "")))) {
			return Result.getResponse(3, TipConstant.MOBILE_INCORRECT);
		}
		ImUser userMap = userService.findUserByPhone(phone);
		if (userMap != null) {
			return Result.getResponse(4, TipConstant.MOBILE_EXISTS);
		}
		if (StringUtils.isBlank(validateNum)) {
			return Result.getResponse(5, TipConstant.VALID_CODE_EMPTY);
		}
		if(smsService.expiredValidate(nationalCode + mobile, SmsType.更换手机号.getCode())){
			return Result.getResponse(6, TipConstant.VALID_CODE_EXPIRED);
		} else if (!smsService.equalValidate(nationalCode + mobile, SmsType.更换手机号.getCode(), validateNum)) {
			return Result.getResponse(6, TipConstant.VALID_CODE_INCORRECT);
		}
		user.setMobile(phone);
		user.setUserName(mobile);
		user.setUpdateTime(System.currentTimeMillis());
		userService.updateById(user);
		PGTalkUserCache.cleanCacheUser(user.getId());
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}


	/**
	 * 解绑第三方平台
	 *
	 * @param type
	 * @param loginUserId
	 * @return
	 * @throws IOException
	 */
	@Login
	@RequestMapping("/unbindOtherLogin")
	@ResponseBody
	@ApiOperation("解绑第三方平台")
	public Result unbindOtherLogin(@RequestParam(defaultValue = "") String type, @ApiIgnore @LoginUser Long loginUserId)
		throws IOException {
		if (loginUserId > 0) {
			if (type.compareToIgnoreCase("qq") != 0 && type.compareToIgnoreCase("wexin") != 0
				&& type.compareToIgnoreCase("weibo") != 0 && type.compareToIgnoreCase("jz") != 0 && type.compareToIgnoreCase("fbs") != 0) {
				return Result.getResponse(2, "暂不支持该平台");
			}
			if (userAuthsService.removeAuthsInfo(loginUserId, type)) {
				return Result.createSuccessData(userAuthsService.getUserOtherStatus(loginUserId));
			}
		}
		return Result.createFail(TipConstant.ERROR);
	}


	@Login
	@RequestMapping("/getCloudMessage")
	@ResponseBody
	@ApiOperation("获取云端消息")
	public Result<MongoPage<MessageObject>> getCloudMessage(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "false") Boolean isAtMsg,
															@RequestParam(defaultValue = "0") Long destId, @RequestParam(defaultValue = "1") int destType, @RequestParam(defaultValue = "") String msgId,
															@RequestParam(defaultValue = "0") int pageNo, @RequestParam(defaultValue = "20") int pageSize, @RequestParam(required = false, defaultValue = "0") Integer type)  {
		if (pageSize > 0 && destId > 0 && (destType == IMConstants.MSG_FROM_P2P || destType == IMConstants.MSG_FROM_GROUP || destType == IMConstants.MSG_FROM_VOICE)) {
			return Result.createSuccessData(msgStoreService.getCloudMessage(loginUserId, destId, destType, msgId, pageNo, pageSize, type, isAtMsg));
		}
		return Result.createSuccessData(new MongoPage<>());
	}

	@Login
	@RequestMapping("/cleanSessionMessage")
	@ResponseBody
	@ApiOperation("删除聊天消息")
	public Result cleanSessionMessage(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Long destId, @RequestParam(defaultValue = "1") int destType) throws IOException {
		if (destId > 0 && (destType == 1 || destType == 2)) {
			msgStoreService.cleanCloudMessage(loginUserId, destId, destType);
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}


	@Login
	@RequestMapping("/delMessage")
	@ResponseBody
	@ApiOperation("删除消息")
	public Result delMessage(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "") String msgId) throws IOException {
		if (StringUtils.isNotBlank(msgId)) {
			msgStoreService.delMessage(loginUserId, msgId);
			return Result.createSimpleSuccess(TipConstant.DEL_SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/cleanOfflineMessage")
	@ResponseBody
	@ApiOperation("清空离线消息")
	public Result cleanOfflineMessage(@ApiIgnore @LoginUser Long loginUserId) throws IOException {
		msgStoreService.cleanAllSession(loginUserId);
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	@Login
	@RequestMapping("/searchSessionMessage")
	@ResponseBody
	@ApiOperation("查询会话消息")
	public Result<MongoPage> searchSessionMessage(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Long destId, @RequestParam(defaultValue = "0") Integer destType
		, @RequestParam(defaultValue = "0") Long memberId,
												  @RequestParam(defaultValue = "0") Integer messageType,
												  @RequestParam(defaultValue = "0") Long beginTime, @RequestParam(defaultValue = "0") Long endTime,
												  @RequestParam(defaultValue = "1") Integer pageNo, @RequestParam(defaultValue = "20") Integer pageSize) throws IOException {
		if (destId > 0 && (destType == 1 || destType == 2)) {
			return Result.createSuccessData(msgStoreService.searchSessionMessage(loginUserId, destId, destType, memberId, messageType, beginTime, endTime, pageNo, pageSize));
		}
		return Result.createSuccessData(new MongoPage());
	}

	/**
	 * 变更用户戳一戳通知开关 chat/updateSettingRock
	 *
	 * @param loginUserId
	 * @return
	 * @throws IOException
	 */
	@Login
	@RequestMapping("/updateSettingRock")
	@ResponseBody
	@ApiOperation("变更用户戳一戳通知开关")
	public Result updateSettingRock(@ApiIgnore @LoginUser Long loginUserId) throws IOException {
		int res = userSettingService.updateUserRock(loginUserId);
		if (res > 0) {
			return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 变更用户用户是否显示在附近的人 chat/updateUserNearbyShow
	 *
	 * @param loginUserId
	 * @return
	 * @throws IOException
	 */
	@ApiOperation("变更用户用户是否显示在附近的人")
	@Login
	@RequestMapping("/updateUserNearbyShow")
	@ResponseBody
	public Result updateUserNearbyShow(@ApiIgnore @LoginUser Long loginUserId) throws IOException {
		int res = userSettingService.updateUserNearbyShow(loginUserId);
		if (res > 0) {
			return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/getTopList")
	@ResponseBody
	@ApiOperation("获取置顶信息")
	public Result<List<Top>> getTopList(@ApiIgnore @LoginUser Long loginUserId) {
		List<Top> topList = topService.getTopList(loginUserId);
		return Result.data(topList);
	}

	@Login
	@RequestMapping("/updateMessageFired")
	@ResponseBody
	@ApiOperation("更新消息阅后即焚")
	public Result updateMessageFired(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "") String msgId) throws IOException {
		if (loginUserId > 0 && StringUtils.isNotBlank(msgId)) {
			msgStoreService.updateMessageOneFired(loginUserId, msgId);
			return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 获取GIF缩略图
	 */
	@GetMapping("/codeList")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "获取GIF缩略图")
	public Result<List<GifVO>> getGifList() {
		List<GifVO> list = new ArrayList<>();
		List<Emoticons> emoticonsList = emoticonsService.getEmoticonsList();
		emoticonsList.forEach(emoticons -> {
			GifVO gifVO = new GifVO();
			gifVO.setTag(emoticons.getTag());
			gifVO.setImageUrl(emoticons.getImageUrl());
			list.add(gifVO);
		});
		return Result.data(list);
	}

	@Login
	@RequestMapping("/isTurnOnDoNotDisturb")
	@ResponseBody
	@ApiOperation("開啓勿擾模式")
	public Result isTurnOnDoNotDisturb(Long userId ,Integer isTurnOnDoNotDisturb,String turnOnDoNotDisturbRule){
		UserSetting userSetting = userSettingService.getUserSetting(userId);
		if (Func.isEmpty(userSetting) || Func.isEmpty(userSetting.getId())) {
			userSetting = userSettingService.initUserSetting(userId);
		}
		if (Func.isNotEmpty(isTurnOnDoNotDisturb)) {
			userSetting.setIsTurnOnDoNotDisturb(isTurnOnDoNotDisturb);
		}
		if (isTurnOnDoNotDisturb.equals(IsEnable.enabled.getCode())){
			userSetting.setTurnOnDoNotDisturbRule(turnOnDoNotDisturbRule);
			userDoNotDisturbManager.addUserTurnOnDoNotDisturb(userId,turnOnDoNotDisturbRule);
		}
		if (isTurnOnDoNotDisturb.equals(IsEnable.notEnabled.getCode())){
			userDoNotDisturbManager.delUserTurnOnDoNotDisturb(userId);
			userSetting.setTurnOnDoNotDisturbRule("");
			userSetting.setIsTurnOnDoNotDisturb(0);
		}
		userSettingService.saveOrUpdate(userSetting);
		userSettingCacheManager.cacheUserSetting(userId,userSetting);

		AppUserSettingVO appUserSettingVO = new AppUserSettingVO();
		appUserSettingVO.setIsTurnOnDoNotDisturb(isTurnOnDoNotDisturb);
		appUserSettingVO.setTurnOnDoNotDisturbRule(turnOnDoNotDisturbRule);
		appUserSettingVO.setIsFansShow(userSetting.getIsFansShow());
		return Result.data(appUserSettingVO);
	}

	@ApiOperation("開啓或關閉查看粉絲權限")
	@Login
	@RequestMapping("/updateUserIsFansShow")
	@ResponseBody
	public Result updateUserIsFansShow(Long userId,Integer isFansShow) {
		UserSetting userSetting = userSettingService.getUserSetting(userId);
		if (Func.isEmpty(userSetting) || Func.isEmpty(userSetting.getId())) {
			userSetting = userSettingService.initUserSetting(userId);
		}
		if (userSetting.getIsFansShow() == null){
			userSettingCacheManager.clearCacheUserSetting(userId);
			userSetting = userSettingService.getUserSetting(userId);
		}
		userSetting.setIsFansShow(isFansShow);
		userSettingService.saveOrUpdate(userSetting);
		userSettingCacheManager.cacheUserSetting(userId,userSetting);

		AppUserSettingVO appUserSettingVO = new AppUserSettingVO();
		appUserSettingVO.setIsTurnOnDoNotDisturb(userSetting.getIsTurnOnDoNotDisturb());
		appUserSettingVO.setTurnOnDoNotDisturbRule(userSetting.getTurnOnDoNotDisturbRule());
		appUserSettingVO.setIsFansShow(isFansShow);
		return Result.data(appUserSettingVO);
	}

	@ApiOperation("開/關自動使用優惠抵扣")
	@RequestMapping("/updateAutoUseDiscount")
	@ResponseBody
	public Result updateAutoUseDiscount(Long userId, Integer autoUseDiscount) {
		UserSetting setting = userSettingService.getUserSetting(userId);
		if (Func.isEmpty(setting) || Func.isEmpty(setting.getId())) {
			setting = userSettingService.initUserSetting(userId);
		}
		setting.setAutoUseDiscount(autoUseDiscount);
		userSettingService.saveOrUpdate(setting);
		userSettingCacheManager.cacheUserSetting(userId,setting);
		return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
	}

	@ApiOperation("設置web自動登出時間")
	@RequestMapping("/updateWebAutoLogoutTime")
	@ResponseBody
	public Result updateWebAutoLogoutTime(Long userId, Integer autoLogoutTime) {
		UserSetting setting = userSettingService.getUserSetting(userId);
		if (Func.isEmpty(setting) || Func.isEmpty(setting.getId())) {
			setting = userSettingService.initUserSetting(userId);
		}
		setting.setAutoLogoutTime(autoLogoutTime);
		userSettingService.saveOrUpdate(setting);
		userSettingCacheManager.cacheUserSetting(userId,setting);
		return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
	}
}
