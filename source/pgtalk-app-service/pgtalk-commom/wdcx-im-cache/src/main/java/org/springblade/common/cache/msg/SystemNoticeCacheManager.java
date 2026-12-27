package org.springblade.common.cache.msg;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 系統通知緩存
 *
 * @author Tyd
 * @date 2022/01/14 16:47
 */
@Component
public class SystemNoticeCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String SYSTEM_NOTICE_RECEIVE_STATUS = "SystemNoticeReceiveStatus:";

	/**
	 *
	 * @param userId
	 * @param type
	 * @param receiveTip true 不接收 false 接收
	 */
	public void updateSystemNoticeReceiveStatus(Long userId, int type, boolean receiveTip) {
		bladeStringRedis.getRedisTemplate().opsForValue().setBit(SYSTEM_NOTICE_RECEIVE_STATUS + type, userId, receiveTip);
	}

	/**
	 *
	 * @param userId
	 * @param type
	 * @return true 訂閱 false 不訂閱
	 */
	public Boolean getSystemNoticeReceiveStatus(Long userId, int type) {
		return !bladeStringRedis.getRedisTemplate().opsForValue().getBit(SYSTEM_NOTICE_RECEIVE_STATUS + type, userId);
	}
}
