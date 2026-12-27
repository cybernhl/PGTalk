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
package org.springblade.auth.granter;

import org.springblade.auth.constant.AuthConstant;
import org.springblade.auth.service.BladeUserDetails;
import org.springblade.auth.utils.TokenUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.im.user.dto.LoginDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.enums.UserRoleType;
import org.springblade.im.user.feign.ILoginClient;
import org.springblade.im.user.vo.AppUserInfo;
import org.springblade.system.user.enums.UserEnum;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.common.exceptions.InvalidGrantException;
import org.springframework.security.oauth2.common.exceptions.UserDeniedAuthorizationException;
import org.springframework.security.oauth2.provider.*;
import org.springframework.security.oauth2.provider.token.AbstractTokenGranter;
import org.springframework.security.oauth2.provider.token.AuthorizationServerTokenServices;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 其他登录
 *
 * @author Chill
 */
public class OtherLoginTokenGranter extends AbstractTokenGranter {

	private static final String GRANT_TYPE = "other_login";

	private final ILoginClient loginClient;

	protected OtherLoginTokenGranter(AuthorizationServerTokenServices tokenServices, ClientDetailsService clientDetailsService, OAuth2RequestFactory requestFactory, ILoginClient loginClient) {
		super(tokenServices, clientDetailsService, requestFactory, GRANT_TYPE);
		this.loginClient = loginClient;
	}

	@Override
	protected OAuth2Authentication getOAuth2Authentication(ClientDetails client, TokenRequest tokenRequest) {
		HttpServletRequest request = WebUtil.getRequest();
		Map<String, String> parameters = new LinkedHashMap<>(tokenRequest.getRequestParameters());
		String userType = Func.toStr(request.getHeader(TokenUtil.USER_TYPE_HEADER_KEY), UserRoleType.MERCHANT.getName());
		LoginDTO loginDTO = new LoginDTO();
		loginDTO.setNationalCode(parameters.get("nationalCode"));
		loginDTO.setAccount(parameters.get("username"));
		loginDTO.setPassword(parameters.get("password"));
		loginDTO.setUserType(userType);
		R<AppUserInfo> result = loginClient.login(loginDTO);
		BladeUserDetails bladeUserDetails;
		if (result.isSuccess()) {
			ImUser user = result.getData().getUser();
			if (Func.isEmpty(result.getData().getRoles())) {
				throw new UserDeniedAuthorizationException(TokenUtil.USER_HAS_NO_ROLE);
			}
			Kv detail = Kv.create().set("type", UserEnum.WEB.getName());
			bladeUserDetails = new BladeUserDetails(user.getId(), "", "", user.getNickName(), user.getName(),
				"", "", result.getData().getRoleId(), Func.join(result.getData().getRoles()), user.getHeadUrl(), user.getMobile(), AuthConstant.ENCRYPT + user.getPwd(),
				detail, true, true, true, user.getStatus() == 0,
				AuthorityUtils.commaSeparatedStringToAuthorityList(Func.join(result.getData().getRoles()))
			);
		} else {
			throw new InvalidGrantException(result.getMsg());
		}
		// 组装认证数据，关闭密码校验
		Authentication userAuth = new UsernamePasswordAuthenticationToken(bladeUserDetails, null, bladeUserDetails.getAuthorities());
		((AbstractAuthenticationToken) userAuth).setDetails(parameters);
		OAuth2Request storedOAuth2Request = getRequestFactory().createOAuth2Request(client, tokenRequest);
		// 返回 OAuth2Authentication
		return new OAuth2Authentication(storedOAuth2Request, userAuth);
	}

}
