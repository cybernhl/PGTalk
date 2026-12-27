package org.springblade.finance.cache;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2020/12/08 10:37
 */
@Component
public class TransformAaCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

    public void lpush(long id, BigDecimal amount) {
        String key = "TransAA_" + id;
		bladeStringRedis.lPush(key, String.valueOf(amount));
    }

    public byte[] lpop(long id) {
        return bladeStringRedis.lPop(("TransAA_" + id));
    }

    public long llength (long id) {
        return bladeStringRedis.lLen("TransAA_" + id);
    }

    public void deleteTransAA(long id) {
        bladeStringRedis.del(("TransAA_" + id));
    }

}
