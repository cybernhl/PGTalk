package org.springblade.third.cache;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PaymentCodeManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String USER_PAYMENT_CODE_KEY = "UserPaymentCode:";
	public static final String PAYMENT_CODE_KEY = "PaymentCode:";

	public String getUserPaymentCode(Long userId) {
		return bladeStringRedis.get(USER_PAYMENT_CODE_KEY + userId);
	}

	public Long getPaymentUser(String paymentCode) {
		return Func.toLong(bladeStringRedis.get(PAYMENT_CODE_KEY + paymentCode), 0);
	}

	public void saveUserPaymentCode(Long userId, String paymentCode, Long second) {
		bladeStringRedis.setEx(USER_PAYMENT_CODE_KEY + userId, paymentCode, second);
		bladeStringRedis.setEx(PAYMENT_CODE_KEY + paymentCode, userId.toString(), second);
	}

	public void delUserPaymentCode(Long userId, String paymentCode) {
		bladeStringRedis.del(USER_PAYMENT_CODE_KEY + userId, PAYMENT_CODE_KEY + paymentCode);
	}

	public Long userPaymentCodeExpired(Long userId) {
		return bladeStringRedis.ttl(USER_PAYMENT_CODE_KEY + userId);
	}


}
