package org.springblade.third.cache;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class RechargeCodeManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String USER_RECHARGE_AMOUNT_KEY = "UserRechargeAmount:";
	public static final String RECHARGE_CODE_KEY = "RechargeCode:";

	public BigDecimal getUserRechargeAmount(String rechargeCode) {
		return new BigDecimal(Func.toStr(bladeStringRedis.get(USER_RECHARGE_AMOUNT_KEY + rechargeCode), "0"));
	}

	public void saveUserRechargeAmount(String rechargeCode, BigDecimal amount, Long second) {
		bladeStringRedis.setEx(USER_RECHARGE_AMOUNT_KEY + rechargeCode, MoneyFormatUtils.toString(amount), second);
	}

	public Long getRechargeUser(String rechargeCode) {
		return Func.toLong(bladeStringRedis.get(RECHARGE_CODE_KEY + rechargeCode), 0);
	}

	public void saveUserRechargeCode(Long userId, String rechargeCode, Long second) {
		bladeStringRedis.setEx(RECHARGE_CODE_KEY + rechargeCode, userId.toString(), second);
	}

	public void delUserRechargeCode(Long userId, String rechargeCode) {
		bladeStringRedis.del(RECHARGE_CODE_KEY + rechargeCode);
	}

}
