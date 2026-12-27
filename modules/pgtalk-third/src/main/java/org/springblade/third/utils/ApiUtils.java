package org.springblade.third.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.management.openmbean.InvalidKeyException;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * aes加密与解密，签名工具类
 *
 */
public class ApiUtils {

	/**
	 * 对数据进行加密
	 * @param dateKey 數據體加密秘鑰
	 * @param data 实体数据
	 * @return
	 */
	public static String encodeData(String dateKey, String data) {
		return encodeData(dateKey, data, false);
	}

	public static String encodeData(String dateKey, String data, boolean isNew) {
		try {
			if (isNew) {
				return AESUtil.encrypt(data, dateKey);
			}
			return ApiAesUtils.encrypt(data, ApiAesUtils.getSecretKey(dateKey));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 对数据进行解密
	 * @param dateKey 數據體加密秘鑰
	 * @param data 实体数据
	 * @return
	 */
	public static String decodeData(String dateKey, String data) {
		return decodeData(dateKey, data, false);
	}


	public static String decodeData(String dateKey, String data, boolean isNew) {
		try {
			if (isNew) {
				return AESUtil.decrypt(data, dateKey);
			}
			return ApiAesUtils.decrypt(data, ApiAesUtils.getSecretKey(dateKey));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 生成数据体
	 *
	 * @param appId
	 * @param secretKey
	 * @param params
	 * @return
	 */
	public static Map<String, String> generateData(String appId, String secretKey, Map<String, String> params) {
		params.put("App_Id", appId);
		params.put("nonce", String.valueOf(nonce()));
		params.put("timestamp", String.valueOf(timestamp()));
		String actualSign = createSignature(secretKey, params);
		params.put("signature", actualSign);
		return params;
	}

	/**
	 * 检查签名
	 *
	 * @param secretKey
	 * @param params
	 * @return
	 */
	public static boolean checkSignature(String secretKey, Map<String, String> params) {
		String oldSignature = params.remove("signature");
		String actualSign = createSignature(secretKey, params);
		return StringUtils.equals(actualSign, oldSignature);
	}

	/**
	 * 创建一个有效的签名。该方法为客户端调用，将在传入的params中添加data、apikey、timestamp、nonce、signature参数。
	 *
	 * @param secretKey
	 * @param params
	 * @return
	 */
	public static String createSignature(String secretKey, Map<String, String> params) {
		params.remove("signature");
		StringBuilder sb = new StringBuilder(1024);
		SortedMap<String, String> map = new TreeMap<>(params);
		for (Map.Entry<String, String> entry : map.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			sb.append(key).append('=').append(urlEncode(value)).append('&');
		}
		// remove last '&':
		sb.deleteCharAt(sb.length() - 1);
		// sign:
		Mac hmacSha256 = null;
		try {
			hmacSha256 = Mac.getInstance("HmacSHA256");
			SecretKeySpec secKey = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
			try {
				hmacSha256.init(secKey);
			} catch (java.security.InvalidKeyException e) {
				e.printStackTrace();
			}
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("No such algorithm: " + e.getMessage());
		} catch (InvalidKeyException e) {
			throw new RuntimeException("Invalid key: " + e.getMessage());
		}
		String payload = sb.toString();
		byte[] hash = hmacSha256.doFinal(payload.getBytes(StandardCharsets.UTF_8));
		return Base64.getEncoder().encodeToString(hash);
	}

	public static String createSignatureV2(String secretKey, Map<String, String> params) {
		params.remove("signature");
		StringBuilder sb = new StringBuilder(1024);
		SortedMap<String, String> map = new TreeMap<>(params);
		for (Map.Entry<String, String> entry : map.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			sb.append(key).append('=').append(urlEncode(value)).append('&');
		}
		// remove last '&':
		sb.deleteCharAt(sb.length() - 1);
		// sign:
		return signature(secretKey, sb.toString());
	}

	public static String signature(String secretKey, String payload) {
		Mac hmacSha256 = null;
		try {
			hmacSha256 = Mac.getInstance("HmacSHA256");
			SecretKeySpec secKey = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
			try {
				hmacSha256.init(secKey);
			} catch (java.security.InvalidKeyException e) {
				e.printStackTrace();
			}
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("No such algorithm: " + e.getMessage());
		} catch (InvalidKeyException e) {
			throw new RuntimeException("Invalid key: " + e.getMessage());
		}
		byte[] hash = hmacSha256.doFinal(payload.getBytes(StandardCharsets.UTF_8));
		return Base64.getEncoder().encodeToString(hash);
	}

	/**
	 * 使用标准URL Encode编码。注意和JDK默认的不同，空格被编码为%20而不是+。
	 *
	 * @param s
	 *            String字符串
	 * @return URL编码后的字符串
	 */
	public static String urlEncode(String s) {
		try {
			return URLEncoder.encode(s, "UTF-8").replaceAll("\\+", "%20");
		} catch (UnsupportedEncodingException e) {
			throw new IllegalArgumentException("UTF-8 encoding not supported!");
		}
	}

	/**
	 * 获取随机正整数
	 */
	public static Integer nonce() {
		return new Random().nextInt(1000000000);
	}

	/**
	 * 获取有效时间戳
	 */
	public static Long timestamp() {
		return System.currentTimeMillis() / 1000;
	}

	/**
	 * 将MAP对象转换为Json字符串
	 *
	 * @return
	 */
	public static String toJson(Map<String, String> map) {
		Gson gson = new GsonBuilder().enableComplexMapKeySerialization().create();
		return gson.toJson(map);
	}

	/**
	 * 将json字符串转Map
	 */
	public static Map<String, String> toMap(String json) {
		Gson gson = new GsonBuilder().enableComplexMapKeySerialization().create();
		Type type = new TypeToken<Map<String, String>>() {
		}.getType();
		return gson.fromJson(json, type);
	}

	public static String getSHA256(String str){
		MessageDigest messageDigest;
		String encdeStr = "";
		try {
			messageDigest = MessageDigest.getInstance("SHA-256");
			byte[] hash = messageDigest.digest(str.getBytes("UTF-8"));
			encdeStr = Hex.encodeHexString(hash);
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		return encdeStr;
	}
}
