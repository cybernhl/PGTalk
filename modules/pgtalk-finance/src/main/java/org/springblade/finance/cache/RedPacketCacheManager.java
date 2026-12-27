package org.springblade.finance.cache;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2020/12/08 10:49
 */
@Component
public class RedPacketCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

    public void lpush(long packetId, BigDecimal m) {
        String key = "redpacket_" + packetId;
		bladeStringRedis.lPush(key, m.stripTrailingZeros().toPlainString());
    }

    public String rpop(long packetId) {
        String key = "redpacket_" + packetId;
        return bladeStringRedis.rPop(key);
    }

    public long llen(long packetId) {
        String key = "redpacket_" + packetId;
        return bladeStringRedis.lLen(key);
    }

}
