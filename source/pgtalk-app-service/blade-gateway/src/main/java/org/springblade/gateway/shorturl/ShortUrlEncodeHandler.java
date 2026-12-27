package org.springblade.gateway.shorturl;

import com.alibaba.cloud.commons.lang.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springblade.gateway.props.ShortUrlProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import javax.validation.constraints.NotNull;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * 长网址转短网址
 *
 * @author Tyd
 * @date 2021/08/26 10:29
 */
@Slf4j
@Component
public class ShortUrlEncodeHandler implements HandlerFunction<ServerResponse> {

	@Autowired
	private AbstractShortUrlService shortUrlService;
	@Autowired
	private ShortUrlProperties properties;

	@Override
	public @NotNull Mono<ServerResponse> handle(@NotNull ServerRequest request) {
		ServerHttpRequest httpRequest = request.exchange().getRequest();
		String longUrl = httpRequest.getQueryParams().getFirst("url");
		try {
			String shortCode = shortUrlService.getShortCode(longUrl);
			String shortRedirectUrl = getHost(httpRequest) + properties.getMatchPath() + shortCode;
			Map<String, String> body = new HashMap<>(2);
			body.put("code", shortCode);
			body.put("redirectUrl", shortRedirectUrl);
			log.info("生成短网址成功，短码：{} ，短网址：{}，原网址：{}", shortCode, shortRedirectUrl, longUrl);
			return ServerResponse.status(HttpStatus.OK)
				.header(HttpHeaders.LOCATION, shortRedirectUrl)
				.body(BodyInserters.fromValue(body));
		} catch (Exception e) {
			return Mono.error(e);
		}
	}

	private String getHost(ServerHttpRequest httpRequest) {
		String host = properties.getHost();
		if (StringUtils.isNotBlank(host)) {
			return host;
		}
		URI uri = httpRequest.getURI();
		return String.format("%s://%s:%s", uri.getScheme(), uri.getHost(), uri.getPort());
	}
}
