package org.springblade.common.cache.announcement;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 公告緩存
 *
 * @author Tyd
 * @date 2021/12/23 10:00
 */
@Slf4j
@Component
public class AnnouncementCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public String LAST_NEW_MSG = "last_official_msg:";

	public String LAST_NEW_ANNOUNCEMENT_MSG = "Last_Announcement_Msg:";

	public static final String ANNOUNCEMENT_DO_NOT_DISTURB = "AnnouncementDoNotDisturb";

	public static final String ANNOUNCEMENT_SUBSCRIPTION_STATUS = "AnnouncementSubscriptionStatus:";

	public String getAnnouncementDoNotDisturb(String userId) {
		return bladeStringRedis.hGet(ANNOUNCEMENT_DO_NOT_DISTURB, userId);
	}

	public boolean setPopupReminder(Long userId) {
		String key = ANNOUNCEMENT_DO_NOT_DISTURB;
		boolean flag = false;
		if (!bladeStringRedis.exists(key)) {
			flag = true;
		}
		bladeStringRedis.hSet(key, userId.toString(), "true");
		if (flag) {
			bladeStringRedis.expire(key, TimeUnit.MINUTES.toSeconds(DateUtils.getDayEndTime()));
		}
		return flag;
	}


	public void addLastMsg(long userId, String msgId) {
		bladeStringRedis.set(LAST_NEW_MSG + userId, msgId);
	}

	public String getLastMsg (long userId) {
		return bladeStringRedis.get(LAST_NEW_MSG + userId);
	}

	public void delLastMsg(long userId) {
		bladeStringRedis.del(LAST_NEW_MSG + userId);
	}

	public void addLastAnnouncementMsg(long userId, int type, String msgId) {
		bladeStringRedis.hSet(LAST_NEW_ANNOUNCEMENT_MSG + userId, type + "", msgId);
	}

	public void delLastAnnouncementMsg(long userId, int type) {
		bladeStringRedis.hDel(LAST_NEW_ANNOUNCEMENT_MSG + userId, type + "");
	}

	public Map<String, String> getAllLastAnnouncementMsg(long userId) {
		return bladeStringRedis.hGetAll(LAST_NEW_ANNOUNCEMENT_MSG + userId);
	}

	public String getLastAnnouncementMsg(long userId, int type) {
		return bladeStringRedis.hGet(LAST_NEW_ANNOUNCEMENT_MSG + userId, type + "");
	}

	/**
	 *
	 * @param userId
	 * @param type
	 * @param subscribe true 不訂閱 false 訂閱
	 */
	public void updateAnnouncementSubscriptionStatus(Long userId, int type, boolean subscribe) {
		bladeStringRedis.getRedisTemplate().opsForValue().setBit(ANNOUNCEMENT_SUBSCRIPTION_STATUS + type, userId, subscribe);
	}

	/**
	 *
	 * @param userId
	 * @param type
	 * @return true 訂閱 false 不訂閱
	 */
	public Boolean getAnnouncementSubscriptionStatus(Long userId, int type) {
		return !bladeStringRedis.getRedisTemplate().opsForValue().getBit(ANNOUNCEMENT_SUBSCRIPTION_STATUS + type, userId);
	}
}
