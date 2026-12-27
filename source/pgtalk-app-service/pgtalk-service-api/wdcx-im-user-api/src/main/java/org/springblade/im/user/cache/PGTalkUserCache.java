package org.springblade.im.user.cache;

import org.springblade.common.enums.IsEnable;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;

/**
 * 用户缓存工具类
 *
 * @author Tyd
 * @date 2021/07/03 16:53
 */
public class PGTalkUserCache {

	private static IAppUserClient userClient;

	public static final String USER_CACHE_ID = "user:id:";

	public static final String PGTALK_USER_CACHE = "PGTalkUser#86400";

	public static final String BUSINESS_CACHE_ID = "business:userId:";

	public static final String PGTALK_BUSINESS_CACHE = "PGTalkBusiness#86400";


	private static IAppUserClient getUserClient() {
		if (userClient == null) {
			userClient = SpringUtil.getBean(IAppUserClient.class);
		}
		return userClient;
	}

	/**
	 * 获取用户
	 *
	 * @param userId 用户id
	 * @return
	 */
	public static ImUser getImUser(Long userId) {
		return CacheUtil.get(PGTALK_USER_CACHE, USER_CACHE_ID, userId, () -> {
			R<ImUser> result = getUserClient().getImUser(userId);
			return result.getData();
		});
	}

	/**
	 * 清除用户缓存
	 * @param userId
	 */
	public static void cleanCacheUser(Long userId) {
		CacheUtil.evict(PGTALK_USER_CACHE, USER_CACHE_ID, userId, Boolean.FALSE);
	}

	/**
	 * 更新用户缓存
	 * @param user
	 */
	public static void updateCacheUser(ImUser user) {
		CacheUtil.put(PGTALK_USER_CACHE, USER_CACHE_ID, user.getId(), user);
	}

	/**
	 * 获取商家
	 *
	 * @param userId 用户id
	 * @return
	 */
	public static Business getBusiness(Long userId) {
		return CacheUtil.get(PGTALK_BUSINESS_CACHE, BUSINESS_CACHE_ID, userId, () -> {
			R<Business> result = getUserClient().getBusinessByUserId(userId, IsEnable.enabled.getCode());
			return result.getData();
		});
	}

	/**
	 * 清除商家缓存
	 * @param userId
	 */
	public static void cleanCacheBusiness(Long userId) {
		CacheUtil.evict(PGTALK_BUSINESS_CACHE, BUSINESS_CACHE_ID, userId, Boolean.FALSE);
	}

	/**
	 * 更新商家缓存
	 * @param business
	 */
	public static void updateCacheBusiness(Business business) {
		CacheUtil.put(PGTALK_BUSINESS_CACHE, BUSINESS_CACHE_ID, business.getUserId(), business);
	}
}
