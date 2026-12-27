package org.springblade.live.shorturl;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 短网址
 *
 * @author Tyd
 * @date 2021/08/26 10:26
 */
public abstract class AbstractShortUrlService {

	@Autowired
	protected BladeStringRedis bladeStringRedis;

	protected static final String code2UrlKeyPrefix = "Gateway:short-code-url:";

	/**
	 * 长网址转换成短码
	 *
	 * @param longUrl
	 * @return 短网址
	 * 调用接口错误时，返回长网址
	 */
	public abstract String getShortCode(String longUrl);

	/**
	 * 根据短网址编码获取长网址
	 *
	 * @param shortCode 短网址编码
	 * @return 长网址
	 */
	protected String getLongUrl(String shortCode) {
		String codeUrlKey = code2UrlKeyPrefix + shortCode;
		return bladeStringRedis.get(codeUrlKey);
	}

}
