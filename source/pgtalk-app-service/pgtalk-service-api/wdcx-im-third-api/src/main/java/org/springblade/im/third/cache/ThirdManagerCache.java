package org.springblade.im.third.cache;

import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.im.third.entity.ApplicationManager;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.feign.IThirdManagerClient;

/**
 * 第三方账号缓存
 *
 * @author Tyd
 * @date 2021/08/31 16:55
 */
public class ThirdManagerCache {

	private static IThirdManagerClient thirdManagerClient;

	public static final String MERCHANT = "merchant:";

	public static final String APPLICATION = "application:";

	public static final String PGTALK_THIRD_CACHE = "PGTalkThirdManager#86400";


	private static IThirdManagerClient getThirdManagerClient() {
		if (thirdManagerClient == null) {
			thirdManagerClient = SpringUtil.getBean(IThirdManagerClient.class);
		}
		return thirdManagerClient;
	}

	/**
	 * 获取商户
	 *
	 * @param appId 商户ID
	 * @return
	 */
	public static MerchantManager getMerchantManager(String appId) {
		return CacheUtil.get(PGTALK_THIRD_CACHE, MERCHANT, appId, () -> {
			R<MerchantManager> result = getThirdManagerClient().getMerchantManager(appId);
			return result.getData();
		});
	}

	/**
	 * 获取应用
	 *
	 * @param appId 应用ID
	 * @return
	 */
	public static ApplicationManager getApplicationManager(String appId) {
		return CacheUtil.get(PGTALK_THIRD_CACHE, APPLICATION, appId, () -> {
			R<ApplicationManager> result = getThirdManagerClient().getApplicationManager(appId);
			return result.getData();
		});
	}

	/**
	 * 清除商户缓存
	 * @param appId
	 */
	public static void cleanCacheMerchant(String appId) {
		CacheUtil.evict(PGTALK_THIRD_CACHE, MERCHANT, appId, Boolean.FALSE);
	}

	/**
	 * 清除应用缓存
	 * @param appId
	 */
	public static void cleanCacheApplication(String appId) {
		CacheUtil.evict(PGTALK_THIRD_CACHE, APPLICATION, appId, Boolean.FALSE);
	}
}
