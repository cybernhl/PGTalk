package org.springblade.activity.cache;

import com.alibaba.fastjson.JSONObject;
import jodd.util.StringPool;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.tuple.KeyPair;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.RsaUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 第三方遊戲緩存管理
 *
 * @author Tyd
 * @date 2022-10-31 10:16
 */
@Component
public class GameCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String GAME_SIGNATURE_KEY = "GameSignatureKey:";

	public static final String GAME_REQUEST_CODE = "GameRequestCode:";

	public static final String GAME_ACTIVITY_WORK_PLAN = "GameActivityWorkPlan";

	public KeyPair generateSignatureKey(Long userId) {
		KeyPair keyPair = RsaUtil.genKeyPair();
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("privateKey", keyPair.getPrivateBase64());
		jsonObject.put("publicKey", keyPair.getPublicBase64());
		bladeStringRedis.setEx(GAME_SIGNATURE_KEY + userId, jsonObject.toJSONString(), TimeUnit.HOURS.toSeconds(6));
		return keyPair;
	}

	public String getSignatureKey(Long userId) {
		return bladeStringRedis.get(GAME_SIGNATURE_KEY + userId);
	}

	public void delSignatureKey(Long userId) {
		bladeStringRedis.del(GAME_SIGNATURE_KEY + userId);
	}

	public String getGameRequestCode(String nonce, Long timestamp) {
		return bladeStringRedis.get(GAME_REQUEST_CODE + nonce + StringPool.COLON + timestamp);
	}

	public void setGameRequestCode(Long userId, String nonce, Long timestamp) {
		bladeStringRedis.setEx(GAME_REQUEST_CODE + nonce + StringPool.COLON + timestamp, userId.toString(), 600L);
	}

	public int getGameActivityWorkPlan() {
		return Func.toInt(bladeStringRedis.get(GAME_ACTIVITY_WORK_PLAN), 0);
	}

	public void incrGameActivityWorkPlan() {
		bladeStringRedis.incr(GAME_ACTIVITY_WORK_PLAN);
	}

	public void initGameActivityWorkPlan() {
		bladeStringRedis.set(GAME_ACTIVITY_WORK_PLAN, "1");
	}
}
