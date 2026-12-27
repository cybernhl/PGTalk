package org.springblade.common.cache.email;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

/**
 * 郵箱驗證碼緩存
 *
 * @author Tyd
 * @date 2022/02/09 17:09
 */
@Component
public class EmailCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String EMAIL_VERIFY_CODE_KEY = "EmailVerifyCode:";

	public String getEmailKey(String email,int type){
		StringJoiner joiner = new StringJoiner(":");
		joiner.add(EMAIL_VERIFY_CODE_KEY);
		joiner.add(email);
		joiner.add(Func.toStr(type));
		return joiner.toString();
	}

	public void addValidCode(String email, int type, String validateNum, long expireDate) {
		String emailKey = getEmailKey(email, type);
		bladeStringRedis.setEx(emailKey, validateNum, TimeUnit.MINUTES.toSeconds(expireDate));
	}

	public boolean checkExpireTime(String email, int type, long expireDate) {
		String emailKey = getEmailKey(email, type);
		Long second = bladeStringRedis.ttl(emailKey);
		Long expireTime = TimeUnit.MINUTES.toSeconds(expireDate - 1);
		return second > expireTime;
	}

	public boolean checkValidCode(String email, int type, String validateNum) {
		String emailKey = getEmailKey(email, type);
		String code = bladeStringRedis.get(emailKey);
		return validateNum.equals(code);
	}
}
