package org.springblade.gateway.filter;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.gateway.provider.AuthProvider;
import org.springblade.gateway.provider.RefererProvider;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.Optional;

/**
 * Ip白名单校验
 *
 * @author Tyd
 * @date 2021/04/19 17:56
 */
@Slf4j
//@Component
@AllArgsConstructor
public class RefererFilter implements GlobalFilter, Ordered {

	private StringRedisTemplate redisTemplate;

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String path = exchange.getRequest().getURI().getPath();
		if (isSkip(path)) {
			return chain.filter(exchange);
		}
		String referer = exchange.getRequest().getHeaders().getFirst(RefererProvider.REFERER_KEY);
		String host = exchange.getRequest().getURI().getHost();
		ServerHttpResponse resp = exchange.getResponse();
		if (StringUtils.isBlank(referer)) {
			log.error("referer為空");
			return unAuth(resp, "illegal domain name access");
		}
		URL url;
		try {
			url = new URL(referer);
		} catch (MalformedURLException e) {
			log.error("referer域名訪問異常===={}", referer);
			return unAuth(resp, "illegal domain name access");
		}
		String appId = exchange.getRequest().getQueryParams().getFirst(RefererProvider.APP_ID_KEY);
		if (StringUtils.isBlank(appId)) {
			return unAuth(resp, "wrong parameter format");
		}
		// 首先判断请求域名和referer域名是否相同
		if (!host.equals(url.getHost())) {
			log.info("appid:{}, referer：{},開始校驗referer", appId, referer);
			String domain = redisTemplate.<String, String>opsForHash().get("ApplicationDomain", appId);
			if (StringUtils.isNotBlank(domain)) {
				String[] uris = domain.split(",");
				Optional<String> match = Arrays.stream(uris).filter(item -> StringUtils.equals(url.getHost(), item)).findFirst();
				if (match.isPresent()) {
					return chain.filter(exchange);
				}
			}
			return unAuth(resp, "access not open");
		}
		return chain.filter(exchange);
	}

	private boolean isSkip(String path) {
		return ! RefererProvider.getDefaultAuthUrl().stream().map(url -> url.replace(AuthProvider.TARGET, AuthProvider.REPLACEMENT)).anyMatch(path::startsWith);
	}

	private Mono<Void> unAuth(ServerHttpResponse resp, String msg) {
		String encode = "pay_error";
		try {
			encode = URLEncoder.encode(msg, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		String url = String.format("/pgTalk-third/pgPay/error?msg=%s", encode);
		resp.setStatusCode(HttpStatus.SEE_OTHER);
		resp.getHeaders().add("Content-Type", "text/plain;charset=UTF-8");
		resp.getHeaders().set("Location", url);
		return resp.setComplete();
	}

	@Override
	public int getOrder() {
		return -101;
	}
}
