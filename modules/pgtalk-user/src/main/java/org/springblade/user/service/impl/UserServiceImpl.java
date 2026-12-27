package org.springblade.user.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.friend.FriendCacheManger;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.*;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.feed.feign.IFeedClient;
import org.springblade.im.friend.entity.Friend;
import org.springblade.im.friend.feign.IFriendClient;
import org.springblade.im.group.feign.IGroupClient;
import org.springblade.im.mapper.UserMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.dto.RandomUserDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.enums.SmsType;
import org.springblade.im.user.vo.ImUserVO;
import org.springblade.system.cache.ParamCache;
import org.springblade.user.cache.UserCacheManager;
import org.springblade.user.config.oss.GoogleCloudStorageConfig;
import org.springblade.user.config.robot.LiveRobotConfig;
import org.springblade.user.config.robot.RobotNickNameConfig;
import org.springblade.user.model.dto.UserSearchDTO;
import org.springblade.user.sender.FanoutSender;
import org.springblade.user.service.*;
import org.springblade.user.utils.QrCodeUtils;
import org.springblade.user.utils.RegexUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * <p>
 * 基础用户 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, ImUser> implements UserService {
    @Autowired
    private IFeedClient feedClient;
    @Autowired
    private SmsService smsService;
    @Autowired
    private UserCacheManager userCacheManager;
    @Autowired
    private FriendCacheManger friendCacheManger;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private FanoutSender fanoutSender;
	@Autowired
	private UserPayService userPayService;
	@Autowired
	private IFriendClient friendClient;
	@Autowired
	private BusinessService businessService;
	@Autowired
	private IGroupClient groupClient;
	@Autowired
	private TopService topService;
	@Autowired
	private UserRealAuthService userRealAuthService;
	@Autowired
	private UserBankCardService userBankCardService;
	@Autowired
	private IUserCreditCardService userCreditCardService;
	@Autowired
	private MessageStoreService messageStoreService;
	@Autowired
	private LiveRobotConfig liveRobotConfig;
	@Autowired
	private GoogleCloudStorageConfig googleCloudStorageConfig;
	@Autowired
	private BladeStringRedis bladeStringRedis;
	@Autowired
	private RobotNickNameConfig robotNickNameConfig;

	private static final ThreadLocalRandom RANDOM = ThreadLocalRandom.current();

	@Override
	public List<ImUser> batchGetUserInfo(List<String> list) throws ExecutionException, InterruptedException {
		List<String> cacheList = list.stream().map(item -> PGTalkUserCache.PGTALK_USER_CACHE + "::" + PGTalkUserCache.USER_CACHE_ID + item).collect(Collectors.toList());
		List<Object> userStringList = userCacheManager.batchGetCacheUser(cacheList);
		List<String> userIdList = new ArrayList<>();
		Map<Long, ImUser> userMap = new HashMap<>();
		for (int i = 0; i < list.size(); i++) {
			ImUser user = (ImUser) userStringList.get(i);
			if (Func.isEmpty(user)) {
				userIdList.add(list.get(i));
			} else {
				userMap.put(user.getId(), user);
			}
		}
		if (!userIdList.isEmpty()) {
			Future<Map<Long, ImUser>> userFutureTask = asyncTaskExecutor.submit(() -> {
				List<ImUser> userList = baseMapper.selectBatchIds(userIdList);
				return userList.stream().filter(item -> YesNoEnum.否.getCode().equals(item.getIsdelete())).collect(Collectors.toMap(ImUser::getId, a -> a, (k1, k2) -> k1));
			});
			userMap.putAll(userFutureTask.get());

		}
		return new ArrayList<>(userMap.values());
	}


    @Override
    public ImUser findUserByPhone(String phone) {
        return this.lambdaQuery().eq(ImUser::getMobile, phone).eq(ImUser::getIsdelete, YesNoEnum.否.getCode()).one();
    }

    @Override
    public ImUser updateProfile(String userId, String nickName, String city, String province, String name, String sign,
                              String sex, String district, String mail, String phoneCode) {
        ImUser user = baseMapper.selectById(userId);
        if (user != null) {
            if (StringUtils.isNotBlank(nickName)) {
				nickName = StringUtils
					.replace(nickName, "\n", "")
					.replace("\"","")
					.replace("\\","");
                user.setNickName(nickName);
                user.setName(nickName);
                // 朋友圈
				feedClient.updateFeed(user.getId(), nickName, "");
				friendCacheManger.refreshFriendCacheNickName(user.getId(), nickName);
			}
			if (StringUtils.isNotBlank(name)) {
				name = StringUtils
					.replace(name, "\n", "")
					.replace("\"","")
					.replace("\\","");
				user.setNickName(name);
				user.setName(name);
				// 朋友圈
				feedClient.updateFeed(user.getId(), name, "");
				friendCacheManger.refreshFriendCacheNickName(user.getId(), name);
			}
            if (!StringUtils.isBlank(district)) {
                user.setDistrict(district);
            }
            if (!StringUtils.isBlank(city)) {
                user.setCity(city);
            }
            if (!StringUtils.isBlank(province)) {
                user.setProvince(province);
            }
            if (!StringUtils.isBlank(sex)) {
                user.setSex(sex);
            }
            if (!StringUtils.isBlank(sign)) {
                user.setSign(sign);
            }
            if (null != mail) {
                user.setMail(mail);
            }
            if (null != phoneCode) {
                user.setPhoneCode(phoneCode);
            }
            updateById(user);
            PGTalkUserCache.cleanCacheUser(user.getId());
        }

        return user;
    }

    @Override
    public List<Map<String, Object>> getUserList(String userId, String mobile, String nationalCode) {
		String phone = Func.isBlank(userId)? mobile : userId;
		if (Func.isBlank(phone)) {
			return new ArrayList<>();
		}
		return this.listMaps(Wrappers.<ImUser>query()
			.select("id", "name", "sign", "headUrl", "nickName", "is_official_star as isOfficialStar")
				.lambda()
			.eq(StringUtils.isNotBlank(phone), ImUser::getId, userId)
			.eq(ImUser::getIsdelete, YesNoEnum.否.getCode())
			.or(StringUtils.isNotBlank(phone), item -> item.eq(ImUser::getUserName, !"0".equals(phone) ? phone.replaceFirst("^0*", "") : phone).eq(ImUser::getSearchMobile, 1).eq(ImUser::getIsdelete,YesNoEnum.否.getCode()))
			// TODO 避免數據過多暫時返回100條
			.last("Limit 100")
		);
    }

    @Override
    public boolean updateFeedBackImage(long userId, String imgUrl) {
		return this.lambdaUpdate().set(ImUser::getFeedBackImage, imgUrl).eq(ImUser::getId, userId).update();
    }

    @Override
    public Result findPwd(String mobile, String pwd, String validateNum, String nationalCode) {
        mobile = mobile.replaceFirst("^0*", "");
        if (StringUtils.isBlank(pwd)) {
            return Result.createFail(TipConstant.PWD_EMPTY);
        }
        if (!RegexUtils.checkPayPwdBy624(pwd)) {
            return Result.createFail(TipConstant.SET_PWD_6_24);
        }
        if (!smsService.equalValidate(nationalCode + mobile, SmsType.找回密码.getCode(), validateNum)) {
            return Result.createFail(TipConstant.VALID_CODE_INCORRECT);
        }
        String phone = nationalCode + mobile;
        ImUser user = findUserByPhone(phone);
        if (user != null) {
            String salt = user.getSalt();
            if (StringUtils.isBlank(salt)) {
                salt = PasswordUtil.getSalt();
                user.setSalt(salt);
            }
            user.setPwd(PasswordUtil.encrypt(DigestUtil.md5Hex(pwd), salt));
            updateById(user);
            return Result.createSuccessData(user);
        } else {
            return Result.createFail(TipConstant.USER_NOT_EXIT);
        }
    }

    @Override
    public Result createRecommendUrl(Long userId) {
        try {
            String recommendUrl = ParamCache.getValue(SysConfigEnum.推荐分享地址.getCode());
            String shareUrl = recommendUrl.replace("UserId", URLEncoder.encode(AESUtil.encrypt(userId.toString(), AESUtil.PUBLIC_KEY, AESUtil.PUBLIC_IV), "UTF-8")).concat("&userId="+userId);
            Map<String, String> resultMap = Maps.newHashMap();
            resultMap.put("shareUrl", shareUrl);
            resultMap.put("qrCode", QrCodeUtils.creatQrCode(shareUrl, 300, 300));
            return Result.createSuccessData(resultMap);
        } catch (Exception e) {
            log.error("推荐分享地址生成失败:" + e.getMessage(), e);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Override
    public Result setReferrer(ImUser user, Long referrerUserId) {
		if (user.getRecommandUserId() != null && user.getRecommandUserId() > 0) {
			return Result.createFail(TipConstant.SETTING_ERROR);
		}
		if (user.getId().equals(referrerUserId)) {
			return Result.createFail(TipConstant.SETTING_ERROR);
		}
		if (Objects.isNull(referrerUserId)) {
			return Result.createFail(TipConstant.RECOMMEND_USER_NOT_EXIT);
		}
		ImUser referrerUser = this.getById(referrerUserId);
		if (Objects.isNull(referrerUser)) {
			return Result.createFail(TipConstant.RECOMMEND_USER_NOT_EXIT);
		}
		if (Func.isNotEmpty(referrerUser.getRecommandUserId()) && user.getId().equals(referrerUser.getRecommandUserId())) {
			return Result.createFail(TipConstant.SETTING_ERROR);
		}
		user.setRecommandUserId(referrerUserId);
		boolean update = this.updateById(user);
		if (update) {
			// 刷新缓存
			PGTalkUserCache.cleanCacheUser(user.getId());
			fanoutSender.sendRecommendMsg(user);
			fanoutSender.sendUpdateRecommendUserMsg(user);
		}
		return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
    }

    @Override
    public Result lifeUserSearch(Long userId, UserSearchDTO dto) {
        QueryWrapper<ImUser> queryWrapper = new QueryWrapper<>();
		// 排除好友
//        String isSubscribe = String.format("IFNULL((SELECT is_subscribe FROM im_feed_fans WHERE im_user.id = feed_user_id and fans_user_id = %s), 0) as isSubscribe", userId);
        // 不排除好友
        String isSubscribe = String.format("IFNULL((CASE( SELECT isFriend FROM im_friend WHERE im_user.id = friendId AND userId = %s ) WHEN 1 THEN 1 ELSE (SELECT is_subscribe FROM im_feed_fans WHERE im_user.id = feed_user_id and fans_user_id = %s)END), 0) as isSubscribe", userId, userId);
        queryWrapper.select("id as userId", "nickName", "sex", "sign", "headUrl", "is_official_star as isOfficialStar", isSubscribe);
        queryWrapper.lambda()
				.apply(StringUtils.isNotBlank(dto.getKeyword()), "nickName REGEXP {0}", dto.getKeyword())
                .ne(ImUser::getId, userId)
				.eq(ImUser::getIsdelete, YesNoEnum.否.getCode())
				.eq(ImUser::getStatus, IsEnable.enabled.getCode())
		// 排除好友
//                .notExists("select friendId from im_friend where im_user.id = friendId and isFriend = 1 and userId = " + userId)
				.last(StringUtils.isNotBlank(dto.getKeyword()), String.format("ORDER BY LOCATE('%s', nickName), createTime desc", dto.getKeyword()))
                .orderByDesc(StringUtils.isBlank(dto.getKeyword()), ImUser::getCreateTime)
        ;
        IPage page = new Page(dto.getPageNo(), dto.getPageSize());
        return Result.createSuccessData(PgPage.of(this.pageMaps(page, queryWrapper)));
    }

	@Override
	public Object getFeedBackImage(Long userId) {
		return baseMapper.getFeedBackImage(userId);
	}

	@Override
	public List<Map<String, Object>> getOfficialAccount(Long userId) {
		List<Map<String, Object>> result = Lists.newArrayList();
		List<ImUserVO> list = baseMapper.getOfficialAccount(userId);
		for (ImUserVO user : list) {
			Map<String, Object> officialFriend = officialFriend(user);
			officialFriend.put("isOfficial", 1);
			String string = JSONObject.toJSONString(user);
			officialFriend.putAll(JSONObject.parseObject(string));
			result.add(officialFriend);
		}
		return result;
	}

	private JSONObject officialFriend(ImUserVO user) {
		user.setSalt("");
		user.setPwd("");
		JSONObject data = JSONObject.parseObject(JSON.toJSONString(user));

		Friend friend = new Friend();
		friend.setRemark(user.getNickName());
		friend.setIsBlack(0);
		friend.setReceiveTip(user.getReceiveTip());
		friend.setScreen(0);
		JSONObject friendData = JSONObject.parseObject(JSON.toJSONString(friend));

		data.putAll(friendData);
		data.put("fscreen", 0);
		return data;
	}

	@Override
	public boolean isExistDelete(String mobile) {
		return this.lambdaQuery().eq(ImUser::getMobile, mobile).eq(ImUser::getIsdelete, YesNoEnum.是.getCode()).last("Limit 1").count() > 0;
	}

	@Override
	public boolean accountLogout(Long userId,String pwd) {
		Result result = userPayService.validatePayPwd(userId, pwd);
		if (!result.isSuccess()){
			return false;
		}
		boolean update = this.lambdaUpdate().eq(ImUser::getId, userId).set(ImUser::getIsdelete, YesNoEnum.是.getCode()).set(ImUser::getStatus,0).update();
		if (update) {
			//關閉商家賬號
			businessService.updateBusinessStatus(userId);
			// 删除银行卡 信用卡 实名认证信息
			userCreditCardService.deleteUserCreditCard(userId);
			userBankCardService.deleteUserBankCard(userId);
			userRealAuthService.deleteUserRealAuth(userId);
			// 資金清零
//			financeClient.cleanBalance(userId);
			asyncTaskExecutor.execute(() -> {
				// 移除置頂
				topService.deleteTop(userId);
				// 刪除朋友圈
				feedClient.deleteUserFeed(userId);
				//刪除用戶的好友
				friendClient.delUserIdFriend(userId);
				//退群
				groupClient.isExitGroupChat(userId);
				// 清理聊天记录
				messageStoreService.cleanAllSession(userId);
				// 清除緩存
				PGTalkUserCache.cleanCacheUser(userId);
			});
		}
		return update;
	}

	@Override
	public boolean getUserPhone(Long userId) {
		ImUser imUser = this.lambdaQuery().eq(ImUser::getId, userId).one();
		String mobile = imUser.getMobile();
		boolean existDelete = isExistDelete(mobile);
		if (!existDelete) {
			return false;
		}
		return true;
	}

	@Override
	public List<ImUser> getRandomUserList(RandomUserDTO dto) {
		return baseMapper.getRandomUserList(dto.getMinUserId(), dto.getMaxUserId(), dto.getLimit(), dto.getFilterUserIds());
	}

	public Integer getRandomNum(Integer max) {
		return RANDOM.nextInt(max) + 1;
	}

	public String getAvatarUrl() {
		return googleCloudStorageConfig.getCdnUrl() +
			StringPool.SLASH +
			googleCloudStorageConfig.getStorageBucket() +
			StringPool.SLASH +
			liveRobotConfig.getFilePath() +
			StringPool.SLASH +
			liveRobotConfig.getPrefix() +
			NumberUtils.format(liveRobotConfig.getDigits(), getRandomNum(liveRobotConfig.getCurrentNum())) +
			StringPool.DOT +
			liveRobotConfig.getSuffix();
	}

	public String getRandomName() {
		Integer poolCount = robotNickNameConfig.getPoolCount();
		Integer randomNum = getRandomNum(poolCount);
		if (poolCount.equals(randomNum)) {
			randomNum = randomNum - 1;
		}
		return robotNickNameConfig.getNickName(randomNum).replace("(\\r\\n|\\n|\\n\\r)", "");
	}

	@Override
	public void updateRandomUserInfo() {
		String value = ParamCache.getValue(SysConfigEnum.直播機器人用戶.getCode());
		Long[] interval = Func.toLongArray(StringPool.DASH,value);
		List<ImUser> list = this.lambdaQuery().ge(ImUser::getId, interval[0]).le(ImUser::getId, interval[1]).list();
		List<String> redisList = new ArrayList<>();
		List<ImUser> users = list.stream().peek(item -> {
			String randomName = getRandomName();
			item.setName(randomName);
			item.setNickName(randomName);
			item.setHeadUrl(getAvatarUrl());
			redisList.add(PGTalkUserCache.PGTALK_USER_CACHE + "::" + PGTalkUserCache.USER_CACHE_ID + item.getId());
		}).collect(Collectors.toList());
		if (users.size() > 0) {
			baseMapper.batchUpdateUser(users);
		}
		if (redisList.size() > 0) {
			bladeStringRedis.del(redisList);
		}
	}
}
