package org.springblade.gateway.shorturl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springblade.gateway.props.ShortUrlProperties;
import org.springblade.gateway.util.ShortUrl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Local实现
 *
 * @author Tyd
 * @date 2021/08/26 10:27
 */
@ConditionalOnProperty(name = "shorturl.type", havingValue = "local", matchIfMissing = true)
@Service
@RequiredArgsConstructor
public class LocalShortUrlService extends AbstractShortUrlService {

	private final ShortUrlProperties properties;

	//第三个参数设为true时，在被使用时会把被使用的数据放到结尾。
	private final Map<String, String> lruMap = new LinkedHashMap<String, String>(1024,0.75F ,true){
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, String> var){
			// 当容量大于指定值时候删除头部元素
			return this.size() > 102400;
		}
	};

	@Override
	public  String getShortCode(String longUrl) {
		String md5Hex = DigestUtils.md5Hex(longUrl);
		return lruMap.computeIfAbsent(md5Hex, key -> {
			ValueOperations<String, String> valueOperations = redisTemplate.opsForValue();
			String shortCode = new ShortUrl(md5Hex).toString();
			String codeUrlKey = code2UrlKeyPrefix + shortCode;
			valueOperations.set(codeUrlKey, longUrl, properties.getTtl());
			return shortCode;
		});
	}
}
