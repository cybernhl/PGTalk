package org.springblade.movie.utils;

import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.movie.interceptor.AuthorizationInterceptor;

import javax.servlet.http.HttpServletRequest;

/**
 * 獲取用戶ID
 *
 * @author Tyd
 * @date 2022/03/24 10:11
 */
public class TokenAuthUtil {

	/**
	 * 获取用户信息
	 *
	 * @return BladeUser
	 */
	public static Long getUserId() {
		HttpServletRequest request = WebUtil.getRequest();
		if (request == null) {
			return null;
		}
		return Func.toLong(request.getAttribute(AuthorizationInterceptor.PGTALK_USER_ID), 0L);
	}

}
