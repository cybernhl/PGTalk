package org.springblade.im.connnection.service.server;

import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Tyd
 * @date 2020/08/03 13:01
 */
@Service
public class ServerInfoService {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public void addServer(String ip, int port) {
		String serverInfo = ip + "_" + port;
		bladeStringRedis.sAdd(RedisConstant.SERVER_DATA, serverInfo);
		bladeStringRedis.getRedisTemplate().convertAndSend(RedisConstant.CHANNEL_SERVER, serverInfo);
	}
}
