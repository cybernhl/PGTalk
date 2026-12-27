package org.springblade.gateway.shorturl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 短网址
 *
 * @author Tyd
 * @date 2021/08/26 10:26
 */
public abstract class AbstractShortUrlService {

	@Autowired
	protected StringRedisTemplate redisTemplate;

	protected static final String code2UrlKeyPrefix = "Gateway:short-code-url:";

	/**
	 * 长网址转换成短码
	 *
	 * @param longUrl
	 * @return 短网址
	 * 调用接口错误时，返回长网址
	 */
	abstract String getShortCode(String longUrl);

	/**
	 * 根据短网址编码获取长网址
	 *
	 * @param shortCode 短网址编码
	 * @return 长网址
	 */
	protected String getLongUrl(String shortCode) {
		String codeUrlKey = code2UrlKeyPrefix + shortCode;
		return redisTemplate.opsForValue().get(codeUrlKey);
	}

}
