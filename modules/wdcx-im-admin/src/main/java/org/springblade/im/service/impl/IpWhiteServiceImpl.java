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
package org.springblade.im.service.impl;

import lombok.AllArgsConstructor;
import org.springblade.im.third.entity.IpWhite;
import org.springblade.im.third.vo.IpWhiteVO;
import org.springblade.im.mapper.IpWhiteMapper;
import org.springblade.im.service.IIpWhiteService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * ip白名单 服务实现类
 *
 * @author BladeX
 * @since 2020-09-02
 */
@Service
@AllArgsConstructor
public class IpWhiteServiceImpl extends ServiceImpl<IpWhiteMapper, IpWhite> implements IIpWhiteService {

	private StringRedisTemplate redisTemplate;

	@Override
	public IPage<IpWhiteVO> selectIpWhitePage(IPage<IpWhiteVO> page, IpWhiteVO ipWhite) {
		return page.setRecords(baseMapper.selectIpWhitePage(page, ipWhite));
	}

	private List<IpWhite> getIpWhite() {
		return this.lambdaQuery().list();
	}

	@Override
	public void refreshWhitelistCache() {

		List<IpWhite> ipWhites = getIpWhite();

		StringBuilder builder = new StringBuilder();

		ipWhites.stream().forEach(ipWhite -> {
			builder.append(ipWhite.getIpAddress());
		});

		redisTemplate.opsForValue().set("ipWhiteList", builder.toString());
	}
}
