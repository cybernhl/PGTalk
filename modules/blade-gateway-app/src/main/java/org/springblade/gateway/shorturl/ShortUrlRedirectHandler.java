package org.springblade.gateway.shorturl;

import com.alibaba.cloud.commons.lang.StringUtils;
import org.springblade.gateway.props.ShortUrlProperties;
import org.springblade.gateway.util.ShortUrl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.validation.constraints.NotNull;

/**
 * 短网址重定向
 *
 * @author Tyd
 * @date 2021/08/26 10:29
 */
@Component
public class ShortUrlRedirectHandler implements HandlerFunction<ServerResponse> {

	@Autowired
	private AbstractShortUrlService shortUrlService;

	@Autowired
	private ShortUrlProperties shortUrlProperties;

	@Override
	public @NotNull Mono<ServerResponse> handle(@NotNull ServerRequest request) {
		ServerWebExchange exchange = request.exchange();
		ServerHttpRequest httpRequest = exchange.getRequest();
		ServerHttpResponse response = exchange.getResponse();
		String path = httpRequest.getPath().value();
		int length = shortUrlProperties.getMatchPath().length();
		String code = path.substring(path.lastIndexOf(shortUrlProperties.getMatchPath()) + length, length + ShortUrl.SHORT_URL_LEN);
		String longUrl = shortUrlService.getLongUrl(code);
		if (StringUtils.isBlank(longUrl)) {
			return ServerResponse.status(HttpStatus.MOVED_PERMANENTLY)
				.header(HttpHeaders.LOCATION, shortUrlProperties.getDefaultUrl())
				.header(HttpHeaders.CONTENT_TYPE, "text/plain;charset=UTF-8")
				.build();
		}
		String url = httpRequest.getURI().toString();
		String paramDelimiter = "?";
		int paraIndex = url.lastIndexOf(paramDelimiter);
		if (paraIndex >= 0 && !url.endsWith(paramDelimiter)) {
			if (longUrl.contains(paramDelimiter)) {
				longUrl = longUrl + "&" + url.substring(paraIndex + 1);
			} else {
				longUrl = longUrl + paramDelimiter + url.substring(paraIndex + 1);
			}
		}

		response.getHeaders().set(HttpHeaders.LOCATION, longUrl);
		//303状态码表示由于请求对应的资源存在着另一个URI，应使用GET方法定向获取请求的资源
		return ServerResponse.status(HttpStatus.SEE_OTHER)
			.header(HttpHeaders.LOCATION, longUrl)
			.header(HttpHeaders.CONTENT_TYPE, "text/plain;charset=UTF-8")
			.build();
	}
}
