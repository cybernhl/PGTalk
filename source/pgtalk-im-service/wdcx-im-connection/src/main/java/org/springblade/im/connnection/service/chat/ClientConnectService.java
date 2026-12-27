package org.springblade.im.connnection.service.chat;

import com.dtp.core.thread.DtpExecutor;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.connnection.service.friend.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 上下限
 *
 * @author Tyd
 * @date 2020/07/28 20:04
 */
@Service
public class ClientConnectService {

    @Autowired
    private FriendService friendService;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

    @Autowired
    private ClientMapService clientService;

	@Autowired
	private BladeStringRedis bladeStringRedis;


    /**
     * 用户在线状态更新
     */
    public void updateOnline(long userId, int device, String sessionId) {
        DeviceType deviceType = clientService.getDeviceType(device);
		bladeStringRedis.hSet(RedisConstant.getOnlineKey(userId), deviceType.getValue() + "", sessionId);
        asyncTaskExecutor.execute(() -> friendService.updateOnline(userId, 1));
    }

	/**
	 * 用户下线
	 *
	 * @param userId 用户
	 * @param device 设备
	 */
	public void deleteOnline(long userId, int device, boolean isOffline) {
		bladeStringRedis.hDel(RedisConstant.getOnlineKey(userId), device + "");
		bladeStringRedis.hDel(RedisConstant.LOGIN_INFO, (userId + "_" + device));
		if (isOffline) {
			asyncTaskExecutor.execute(() -> friendService.updateOnline(userId, 0));
		}
	}

	/**
	 * 用户是否在线
	 *
	 * @param userId 用户Id
	 * @return true: 在线
	 */
	public boolean isOnline(long userId) {
		return bladeStringRedis.exists(RedisConstant.getOnlineKey(userId));
	}

	/**
	 * 用户是否离线
	 *
	 * @param userId 用户Id
	 * @return true: 离线
	 */
	public boolean isOffline(long userId) {
		return !isOnline(userId);
	}
}
