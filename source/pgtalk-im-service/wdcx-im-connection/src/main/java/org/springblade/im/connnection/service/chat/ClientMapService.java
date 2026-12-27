package org.springblade.im.connnection.service.chat;

import com.corundumstudio.socketio.SocketIOClient;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.user.UserRedisMap;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.common.ConnectionHashMap;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class ClientMapService {

	private static Logger log = LoggerFactory.getLogger(ClientMapService.class);

	@Autowired
	private ImSocketConfig socketConfig;

	@Autowired
	private UserRedisMap userRedisMap;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public final static ConnectionHashMap clientMap = new ConnectionHashMap();


	public DeviceType getDeviceType(int device) {
		if (device == IMConstants.DEV_ANDROID || device == IMConstants.DEV_IOS) {
			return DeviceType.MOBILE;
		} else if (device == IMConstants.DEV_PC || device == IMConstants.DEV_WEB) {
			return DeviceType.WEB;
		}
		return null;
	}

	public void addClient(final long userId, final int device, SocketIOClient client) {
		if (userId <= 0 || client == null) {
			log.error("添加 到client map时参数不对=" + userId + "," + client);
			return;
		}
		DeviceType deviceType = getDeviceType(device);
		String socketAddress = socketConfig.getNodeData();
		userRedisMap.addUserIpToRedis(userId, deviceType, socketAddress);
		ClientMapService.clientMap.put(userId, deviceType, client);

	}


	public void removeClient(long userId, int deviceId) {
		ClientMapService.clientMap.remove(userId, deviceId);
	}

	public void removeRedisUserIp(long userId, int deviceId) {
		userRedisMap.removeUserIpFromRedis(userId, deviceId);
	}

	public int getDeviceId(SocketIOClient client) {
		for (String key : clientMap.keySet()) {
			if (client.equals(clientMap.get(key))) {
				return Integer.parseInt(key.split("-")[1]);
			}
		}
		return 999;
	}

	public long getUserId(SocketIOClient client) {
		for (String key : clientMap.keySet()) {
			if (client.getSessionId().equals(clientMap.get(key).getSessionId())) {
				return Integer.parseInt(key.split("-")[0]);
			}
		}
		return 0L;
	}

	public String getUserIp(long userId, int deviceId) {
		return userRedisMap.getUserIp(userId, deviceId);
	}

	/**
	 * 获取其它在线的终端
	 *
	 * @param userId
	 * @param client
	 * @return
	 */
	public List<SocketIOClient> getOtherClient(long userId, SocketIOClient client) {
		List<SocketIOClient> clients = new ArrayList<SocketIOClient>();

		SocketIOClient webClient = ClientMapService.clientMap.get(userId, DeviceType.WEB);
		if (webClient != null && webClient != client) {
			clients.add(webClient);
		}

		SocketIOClient mobileClient = ClientMapService.clientMap.get(userId, DeviceType.MOBILE);
		if (mobileClient != null && mobileClient != client) {
			clients.add(mobileClient);
		}

		return clients;
	}

	/**
	 * 根据用户获取所有发送者在线终端
	 *
	 * @param userId
	 * @return
	 */
	public List<SocketIOClient> getClient(long userId, int device) {
		DeviceType deviceType = getDeviceType(device);
		List<SocketIOClient> clients = new ArrayList<SocketIOClient>();
		SocketIOClient client = ClientMapService.clientMap.get(userId, deviceType);
		if (client != null) {
			clients.add(client);
		}
		return clients;
	}

	public SocketIOClient getClient(long userId, DeviceType deviceType) {
		return ClientMapService.clientMap.get(userId, deviceType);
	}

	/**
	 * 获取用户在线状态
	 *
	 * @param userId
	 * @return
	 */
	public boolean getOnlineStatus(long userId) {
		String key = RedisConstant.getOnlineKey(userId);
		boolean online = false;
		Long userIdKey = bladeStringRedis.hLen(key);
		if (userIdKey != null && userIdKey > 0L) {
			online = true;
		}
		SocketIOClient webClient = ClientMapService.clientMap.get(userId, DeviceType.WEB);
		if (webClient != null && !online) {
			online = true;
			bladeStringRedis.hSet(key, DeviceType.WEB.getValue() + "", webClient.getSessionId().toString());
		}
		SocketIOClient mobileClient = ClientMapService.clientMap.get(userId, DeviceType.MOBILE);
		if (mobileClient != null && !online) {
			online = true;
			bladeStringRedis.hSet(key, DeviceType.MOBILE.getValue() + "", mobileClient.getSessionId().toString());
		}
		return online;
	}

	public void cleanAllClient() {
		try {
			String nodeData = socketConfig.getNodeData();
			String userIpKey = "user_ip_*";
			Set<String> keySet = bladeStringRedis.keys(userIpKey);
			int count = 0;
			List<String> list = Lists.newArrayList();
			for (String userIp : keySet) {
				String value = bladeStringRedis.get(userIp);
				if (StringUtils.contains(nodeData, value)) {
					bladeStringRedis.del(userIp);
					String[] split = userIp.split("_");
					String userId = split[2];
					list.add(userId);
					count++;
				}
			}
			log.info("共清除了" + count + "个客户端");
			String onlineKey = "online_";
			count = 0;
			for (String userId : list) {
				bladeStringRedis.del(onlineKey.concat(userId));
				count++;
			}
			log.info("共清除了" + count + "个在线状态");
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}
	}
}
