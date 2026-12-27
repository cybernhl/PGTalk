/**
 * Copyright (c) 2016-2019 人人开源 All rights reserved.
 *
 * https://www.renren.io
 *
 * 版权所有，侵权必究！
 */

package org.springblade.movie.interceptor;


import io.jsonwebtoken.Claims;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.cache.user.TokenCacheManager;
import org.springblade.common.utils.JwtUtils;
import org.springblade.core.secure.exception.SecureException;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 权限(Token)验证
 *
 * @author Mark sunlightcs@gmail.com
 */
@Component
public class AuthorizationInterceptor extends HandlerInterceptorAdapter {

	public static final String PGTALK_USER_ID = "PGTalkUserId";

	@Autowired
	private JwtUtils jwtUtils;

	@Autowired
	private TokenCacheManager tokenCacheManager;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Login annotation;
        if(handler instanceof HandlerMethod) {
            annotation = ((HandlerMethod) handler).getMethodAnnotation(Login.class);
        }else{
            return true;
        }

        if(annotation == null){
            return true;
        }

        // 获取用户凭证
        String token = Func.toStr(request.getHeader("token"), request.getParameter("token"));
        if(StringUtils.isBlank(token)){
			request.setAttribute(PGTALK_USER_ID, 0);
			return true;
        }

        Claims claims = jwtUtils.getClaimByToken(token);
        if(claims == null || jwtUtils.isTokenExpired(claims.getExpiration())){
			throw new SecureException("用戶授權已過期");
        }

		String tokenCache = tokenCacheManager.getAppToken(claims.getSubject());

        if (StringUtils.isBlank(tokenCache) || !StringUtils.equals(token, tokenCache)) {
			throw new SecureException("用戶授權失敗");
        }

        //设置userId到request里，后续根据userId，获取用户信息
        request.setAttribute(PGTALK_USER_ID, claims.getSubject());

        return true;
    }
}
