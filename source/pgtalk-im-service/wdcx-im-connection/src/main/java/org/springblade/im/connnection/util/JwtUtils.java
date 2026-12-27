/**
 * Copyright (c) 2016-2019 人人开源 All rights reserved.
 * <p>
 * https://www.renren.io
 * <p>
 * 版权所有，侵权必究！
 */

package org.springblade.im.connnection.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.connnection.conf.JwtConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * jwt工具类
 *
 * @author Mark sunlightcs@gmail.com
 */
@Component
public class JwtUtils {

	@Autowired
	private BladeStringRedis bladeRedis;

	@Autowired
	private JwtConfig jwtConfig;

	/**
	 * 生成jwt token
	 */
	public String generateToken(String userId, DeviceType deviceType) {
		Date nowDate = new Date();
		//过期时间
		Date expireDate = new Date(nowDate.getTime() + jwtConfig.getExpire() * 1000);

		String token = Jwts.builder()
			.setHeaderParam("typ", "JWT")
			.setSubject(userId)
			.setIssuedAt(nowDate)
			.setExpiration(expireDate)
			.signWith(SignatureAlgorithm.HS512, jwtConfig.getSecret())
			.compact();
		String key = RedisConstant.APP_TOKEN + userId;
		if (deviceType == DeviceType.WEB) {
			key = RedisConstant.WEB_TOKEN + userId;
		}
		bladeRedis.setEx(key, token, jwtConfig.getExpire());
		return token;
	}

	/**
	 * 生成jwt token
	 */
	public String generateToken(String userId, long expireTime) {

		Date nowDate = new Date();

		//过期时间
		Date expireDate = new Date(nowDate.getTime() + expireTime * 1000);

		return Jwts.builder()
			.setHeaderParam("typ", "JWT")
			.setSubject(userId)
			.setIssuedAt(nowDate)
			.setExpiration(expireDate)
			.signWith(SignatureAlgorithm.HS256, jwtConfig.getSecret())
			.compact();
	}

	public Claims getClaimByToken(String token) {
		try {
			return Jwts.parserBuilder()
				.setSigningKey(jwtConfig.getSecret()).build()
				.parseClaimsJws(token).getBody();
		} catch (ExpiredJwtException e) {
			return e.getClaims();
		}
	}

	/**
	 * token是否过期
	 * @return true：过期
	 */
	public boolean isTokenExpired(Date expiration) {
		return expiration.before(new Date());
	}

}
