package org.springblade.im.connnection.service.chat;

import com.corundumstudio.socketio.AuthorizationListener;
import com.corundumstudio.socketio.HandshakeData;
import io.jsonwebtoken.Claims;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * 认证
 *
 * @author Tyd
 * @date 2020-08-27 15:01
 */
@Service
public class ImAuthorizationListener implements AuthorizationListener {

	private static Logger log = LoggerFactory.getLogger(ImAuthorizationListener.class);

	@Autowired
	private JwtUtils jwtUtils;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Override
	public boolean isAuthorized(HandshakeData data) {
		String token = data.getSingleUrlParam("token");
		String deviceStr = data.getSingleUrlParam("device");
		if (StringUtils.isAnyBlank(token, deviceStr)) {
			return false;
		}
		long startTime = System.currentTimeMillis();
		Claims claim = null;
		try {
			claim = jwtUtils.getClaimByToken(token);
			log.warn("jwt解析耗时：{}", (System.currentTimeMillis() - startTime));
			if(claim == null || jwtUtils.isTokenExpired(claim.getExpiration())){
				log.info("認證失敗:{}", token);
				return false;
			}
		} catch (Exception e) {
			log.error("jwt解析失敗:{}", token);
			return false;
		}
		int device = Integer.parseInt(deviceStr);
		String tokenCache = null;
		if (device == IMConstants.DEV_ANDROID || device == IMConstants.DEV_IOS) {
			tokenCache = bladeStringRedis.get(RedisConstant.APP_TOKEN + claim.getSubject());
		}
		if (device == IMConstants.DEV_WEB) {
			tokenCache = bladeStringRedis.get(RedisConstant.WEB_TOKEN + claim.getSubject());
		}
		if (StringUtils.isBlank(tokenCache) || !StringUtils.equals(token, tokenCache)) {
			log.error("token已变更:{}", claim.getSubject());
			return false;
		}
		data.getUrlParams().put("userId", Collections.singletonList(claim.getSubject()));
		log.info("用户:{}, Socket认证成功", claim.getSubject());
		return true;
	}

}
