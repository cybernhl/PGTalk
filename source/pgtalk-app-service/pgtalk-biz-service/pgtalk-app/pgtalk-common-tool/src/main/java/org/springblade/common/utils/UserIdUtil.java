package org.springblade.common.utils;

import java.math.BigInteger;
import java.util.ArrayList;

/**
 * 用户ID加解密
 *
 * @author Tyd
 * @date 2021/05/13 10:30
 */
public class UserIdUtil {

	/**
	 * 加密
	 * @param password
	 * @return
	 */
	public static String encrypt(String password) {
		if (password == null) {
			return "";
		}
		if (password.length() == 0) {
			return "";
		}
		BigInteger bi_passwd = new BigInteger(password.getBytes());
		BigInteger bi_r0 = new BigInteger("01213910847463829232312312");
		BigInteger bi_r1 = bi_r0.xor(bi_passwd);
		return bi_r1.toString(16);
	}

	/**
	 * 解密
	 * @param encrypted
	 * @return
	 */
	public static String decrypt(String encrypted) {
		if (encrypted == null) {
			return "";
		}
		if (encrypted.length() == 0) {
			return "";
		}
		BigInteger bi_confuse = new BigInteger("01213910847463829232312312");
		try {
			BigInteger bi_r1 = new BigInteger(encrypted, 16);
			BigInteger bi_r0 = bi_r1.xor(bi_confuse);
			return new String(bi_r0.toByteArray());
		} catch (Exception e) {
			return "";
		}
	}

	public static Long[] splitLong(String ids) {
		if ((ids == null) || (ids.length() == 0)) {
			return new Long[0];
		}
		if (!ids.contains(",")) {
			Long[] id = new Long[1];
			id[0] = Long.parseLong(ids);
			return id;
		}
		ArrayList<Long> list = new ArrayList<>();
		String[] idString = ids.split(",");
		for (String id : idString) {
			if ((id != null) && (id.trim().length() > 0)) {
				list.add(Long.parseLong(id));
			}
		}
		return list.toArray(new Long[0]);
	}
}
