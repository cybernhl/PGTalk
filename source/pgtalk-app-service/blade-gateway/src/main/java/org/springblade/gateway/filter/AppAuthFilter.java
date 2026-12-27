/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.jwt.props.JwtProperties;
import org.springblade.gateway.props.AuthProperties;
import org.springblade.gateway.provider.AppAuthProvider;
import org.springblade.gateway.provider.RequestProvider;
import org.springblade.gateway.provider.ResponseProvider;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR;

/**
 * 鉴权认证
 *
 * @author Chill
 */
@Slf4j
@Component
@AllArgsConstructor
public class AppAuthFilter implements GlobalFilter, Ordered {
	private final AuthProperties authProperties;
	private final ObjectMapper objectMapper;
	private final JwtProperties jwtProperties;
	private final StringRedisTemplate stringRedisTemplate;

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		//校验 Token 放行
		String originalRequestUrl = RequestProvider.getOriginalRequestUrl(exchange);
		String path = exchange.getRequest().getURI().getPath();
		if (isAuthSkip(originalRequestUrl) || isSkip(path)) {
			return chain.filter(exchange);
		}
		//校验 Token 合法性
		ServerHttpResponse resp = exchange.getResponse();
		String headerToken = exchange.getRequest().getHeaders().getFirst(AppAuthProvider.AUTH_KEY);
		String paramToken = exchange.getRequest().getQueryParams().getFirst(AppAuthProvider.AUTH_KEY);
		if (StringUtils.isBlank(headerToken) && StringUtils.isBlank(paramToken)) {
			log.error("请求地址====={}, token为空", path);
			return unAuth(resp, "尚未登入,請先登入");
		}
		String auth = StringUtils.isBlank(headerToken) ? paramToken : headerToken;
		Claims claims;
		try {
			claims = Jwts.parserBuilder()
				.setSigningKey(jwtProperties.getAppSignKey()).build()
				.parseClaimsJws(auth).getBody();
		} catch (ExpiredJwtException e) {
			claims = e.getClaims();
			log.error("用戶:{},请求地址====={}, 請求token:{}, token過期", claims.getSubject(), path, auth, e);
		} catch (Exception e) {
			log.error("请求地址====={}, 請求token:{}, token解析失败", path, auth, e);
			return unAuth(resp, "登入失敗");
		}
		if (claims == null || claims.getExpiration().before(new Date())) {
			log.error("请求地址====={}, 請求token:{}, token過期", path, auth);
			return unAuth(resp, "登入已過期,請重新登入");
		}
		String subject = claims.getSubject();
		ServerHttpRequest request = exchange.getRequest();

		String tokenCache = stringRedisTemplate.opsForValue().get("appToken_" + subject);
		String webTokenCache = stringRedisTemplate.opsForValue().get("webToken_" + subject);

		if (StringUtils.isBlank(tokenCache) && StringUtils.isBlank(webTokenCache)) {
			log.error("用戶:{},请求地址====={}, 請求token:{}, 服務器token過期", subject, path, auth);
			return unAuth(resp, "登入已過期,請重新登入");
		}
		if (!StringUtils.equals(auth, tokenCache) && !StringUtils.equals(auth,webTokenCache)) {
			Claims newClaims;
			if (StringUtils.isNotBlank(tokenCache)) {
				newClaims = Jwts.parserBuilder()
					.setSigningKey(jwtProperties.getAppSignKey()).build()
					.parseClaimsJws(tokenCache).getBody();
			} else {
				newClaims = Jwts.parserBuilder()
					.setSigningKey(jwtProperties.getAppSignKey()).build()
					.parseClaimsJws(webTokenCache).getBody();
			}
			Date issuedAt = newClaims.getIssuedAt();
			if (!isTokenTakeEffect(issuedAt)) {
				log.error("用戶:{},请求地址====={},超過token有效期, fromToken:{}, cacheToken: {}", subject, path, auth, tokenCache);
				// 重写路径
				URI uri = UriComponentsBuilder.fromUriString("lb://pgTalk-user/common/getLastLoginInfo?userId=" + subject).build().toUri();
				ServerHttpRequest newRequest = request.mutate().method(HttpMethod.GET).uri(uri).build();
				Route route = exchange.getAttribute(GATEWAY_ROUTE_ATTR);
				Route newRoute = Route.async().asyncPredicate(route.getPredicate())
					.filters(route.getFilters())
					.id(route.getId()).order(route.getOrder())
					.uri(uri).build();
				exchange.getAttributes().put(GATEWAY_ROUTE_ATTR, newRoute);
				return chain.filter(exchange.mutate().request(newRequest.mutate().build()).build());
			}
			log.info("用戶:{},请求地址====={}, fromToken:{}, cacheToken: {},在token有效期内正常處理", subject, path, auth, tokenCache);
		}
		ServerHttpRequest newRequest = request.mutate()
			.header("PGTalkUserId", subject)
			.build();
		return chain.filter(exchange.mutate().request(newRequest.mutate().build()).build());
	}

	private boolean isTokenTakeEffect(Date date) {
		Instant instant = date.toInstant();
		Date from = Date.from(instant.plus(jwtProperties.getBufferTime()));
		Date now = new Date();
		log.debug("当前时间:{}, 发布时间:{}, 有效期:{}", now, date, from);
		return now.before(from);
	}

	private boolean isSkip(String path) {
		return AppAuthProvider.getDefaultSkipUrl().stream().map(url -> url.replace(AppAuthProvider.TARGET, AppAuthProvider.REPLACEMENT)).anyMatch(path::startsWith)
			|| authProperties.getSkipUrl().stream().map(url -> url.replace(AppAuthProvider.TARGET, AppAuthProvider.REPLACEMENT)).anyMatch(path::startsWith);
	}

	private boolean isAuthSkip(String path) {
		return !AppAuthProvider.getDefaultAuthUrl().stream().map(url -> url.replace(AppAuthProvider.TARGET, AppAuthProvider.REPLACEMENT)).anyMatch(path::startsWith);
	}

	private Mono<Void> unAuth(ServerHttpResponse resp, String msg) {
		resp.setStatusCode(HttpStatus.OK);
		resp.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
		String result = "";
		try {
			result = objectMapper.writeValueAsString(ResponseProvider.unAuth(601, msg));
		} catch (JsonProcessingException e) {
			log.error(e.getMessage(), e);
		}
		DataBuffer buffer = resp.bufferFactory().wrap(result.getBytes(StandardCharsets.UTF_8));
		return resp.writeWith(Flux.just(buffer));
	}


	@Override
	public int getOrder() {
		return -100;
	}

}
