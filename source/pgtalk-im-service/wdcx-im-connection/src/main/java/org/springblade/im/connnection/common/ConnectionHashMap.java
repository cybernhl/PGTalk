package org.springblade.im.connnection.common;

import com.corundumstudio.socketio.SocketIOClient;
import org.springblade.im.common.tool.consant.DeviceType;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Tyd
 * @date 2020/08/06 15:49
 */
public class ConnectionHashMap {

	private final Map<String, SocketIOClient> clientMap = new ConcurrentHashMap<>();

	public void put(long userId, DeviceType deviceType, SocketIOClient client) {
		if (client == null) {
			return;
		}
		clientMap.put(userId + "-" + deviceType.getValue(), client);
	}

	public void remove(long userId, int device) {
		remove(userId + "-" + device);
	}

	public void remove (String key) {
		clientMap.remove(key);
	}

	public SocketIOClient get(long userId, DeviceType deviceType) {
		int device = deviceType.getValue();
		return get(userId + "-" + device);
	}

	public SocketIOClient get(String key) {
		return clientMap.get(key);
	}

	public Collection<SocketIOClient> values() {
		return clientMap.values();
	}

	public Set<String> keySet() {
		return clientMap.keySet();
	}

	public Set<Map.Entry<String, SocketIOClient>> entrySet() {
		return clientMap.entrySet();
	}
}
