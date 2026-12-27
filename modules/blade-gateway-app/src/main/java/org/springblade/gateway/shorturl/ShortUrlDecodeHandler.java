package org.springblade.gateway.shorturl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import javax.validation.constraints.NotNull;
import java.util.Collections;

/**
 * 短网址转长网址
 *
 * @author Tyd
 * @date 2021/08/26 10:29
 */
@Component
public class ShortUrlDecodeHandler implements HandlerFunction<ServerResponse> {
	@Autowired
	private AbstractShortUrlService shortUrlService;

	@Override
	public @NotNull Mono<ServerResponse> handle(@NotNull ServerRequest request) {
		ServerHttpRequest httpRequest = request.exchange().getRequest();
		String code = httpRequest.getQueryParams().getFirst("code");
		try {
			String longUrl = shortUrlService.getLongUrl(code);
			return ServerResponse.status(HttpStatus.OK)
				.header("Long-Url", longUrl)
				.body(BodyInserters.fromValue(Collections.singletonMap("longUrl", longUrl)));
		} catch (Exception e) {
			return Mono.error(e);
		}
	}
}
