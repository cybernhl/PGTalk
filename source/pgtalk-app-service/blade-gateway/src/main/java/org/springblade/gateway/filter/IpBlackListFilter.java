package org.springblade.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.gateway.provider.AuthProvider;
import org.springblade.gateway.provider.IpBlackListProvider;
import org.springblade.gateway.provider.ResponseProvider;
import org.springblade.gateway.util.IPWhiteListUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.support.ipresolver.RemoteAddressResolver;
import org.springframework.cloud.gateway.support.ipresolver.XForwardedRemoteAddressResolver;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * Ip白名单校验
 *
 * @author Tyd
 * @date 2021/04/19 17:56
 */
@Slf4j
@Component
@AllArgsConstructor
public class IpBlackListFilter implements GlobalFilter, Ordered {

	private StringRedisTemplate redisTemplate;
	private final ObjectMapper objectMapper;

	private final RemoteAddressResolver remoteAddressResolver = XForwardedRemoteAddressResolver
		.maxTrustedIndex(Integer.MAX_VALUE);

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		try {
			String path = exchange.getRequest().getURI().getPath();
			if (isSkip(path)) {
				return chain.filter(exchange);
			}
			InetSocketAddress remoteAddress = remoteAddressResolver.resolve(exchange);
			String clientIp = remoteAddress.getAddress().getHostAddress();
			String ipWhiteList = redisTemplate.opsForValue().get("ipWhiteList");
			ServerHttpResponse resp = exchange.getResponse();
			if (!IPWhiteListUtil.checkLoginIP(clientIp, ipWhiteList)) {
				log.info("intercept invalid request from forbidden ip {}", clientIp);
				return unAuth(resp, "ip restricted access");
			}
		} catch (Exception e) {
			log.error("IpBlackListFilter error", e);
		}
		return chain.filter(exchange);

	}

	private boolean isSkip(String path) {
		return ! IpBlackListProvider.getDefaultAuthUrl().stream().map(url -> url.replace(AuthProvider.TARGET, AuthProvider.REPLACEMENT)).anyMatch(path::startsWith)
			|| IpBlackListProvider.getDefaultSkipUrl().stream().map(url -> url.replace(AuthProvider.TARGET, AuthProvider.REPLACEMENT)).anyMatch(path::startsWith);
	}

	private Mono<Void> unAuth(ServerHttpResponse resp, String msg) {
		resp.setStatusCode(HttpStatus.FORBIDDEN);
		resp.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
		String result = "";
		try {
			result = objectMapper.writeValueAsString(ResponseProvider.response(1009, msg));
		} catch (JsonProcessingException e) {
			log.error(e.getMessage(), e);
		}
		DataBuffer buffer = resp.bufferFactory().wrap(result.getBytes(StandardCharsets.UTF_8));
		return resp.writeWith(Flux.just(buffer));
	}

	@Override
	public int getOrder() {
		return -101;
	}
}
