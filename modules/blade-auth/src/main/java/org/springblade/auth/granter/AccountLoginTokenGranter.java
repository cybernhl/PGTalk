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
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.user.dto.LoginDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.user.enums.UserEnum;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.common.exceptions.InvalidGrantException;
import org.springframework.security.oauth2.provider.*;
import org.springframework.security.oauth2.provider.token.AbstractTokenGranter;
import org.springframework.security.oauth2.provider.token.AuthorizationServerTokenServices;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * App账号登录认证类
 *
 * @author Chill
 */
public class AccountLoginTokenGranter extends AbstractTokenGranter {

	private static final String GRANT_TYPE = "account_login";

	private final IAppUserClient appUserClient;

	protected AccountLoginTokenGranter(AuthorizationServerTokenServices tokenServices, ClientDetailsService clientDetailsService, OAuth2RequestFactory requestFactory, IAppUserClient appUserClient) {
		super(tokenServices, clientDetailsService, requestFactory, GRANT_TYPE);
		this.appUserClient = appUserClient;
	}

	@Override
	protected OAuth2Authentication getOAuth2Authentication(ClientDetails client, TokenRequest tokenRequest) {

		Map<String, String> parameters = new LinkedHashMap<>(tokenRequest.getRequestParameters());

		LoginDTO loginDTO = new LoginDTO();
		loginDTO.setNationalCode(parameters.get("nationalCode"));
		loginDTO.setAccount(parameters.get("username"));
		loginDTO.setPassword(parameters.get("password"));
		loginDTO.setUuid(parameters.get("uuid"));
		loginDTO.setDevice(Integer.parseInt(parameters.get("device")));

		R<ImUser> result = appUserClient.login(loginDTO);

		BladeUserDetails bladeUserDetails;
		if (result.isSuccess()) {
			ImUser user = result.getData();
			if (Func.isEmpty(user)) {
				throw new InvalidGrantException("用户不存在");
			}
			Kv detail = Kv.create().set("type", UserEnum.APP.getName());
			bladeUserDetails = new BladeUserDetails(user.getId(), "", "", user.getNickName(), user.getName(),
				"", "", "", "app", user.getHeadUrl(), user.getMobile(), AuthConstant.ENCRYPT + user.getPwd(),
				detail, true, true, true, user.getStatus() == 0,
				AuthorityUtils.commaSeparatedStringToAuthorityList("app")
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
