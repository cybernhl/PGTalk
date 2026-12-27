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
package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.im.mapper.AreaInfoMapper;
import org.springblade.im.operation.entity.AreaInfo;
import org.springblade.operation.config.ApplicationConfig;
import org.springblade.operation.service.IAreaInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

/**
 * 国家或区号信息 服务实现类
 *
 * @author BladeX
 * @since 2020-03-18
 */
@Slf4j
@Service
public class AreaInfoServiceImpl extends ServiceImpl<AreaInfoMapper, AreaInfo> implements IAreaInfoService {

	@Autowired
	private ApplicationConfig applicationConfig;

	@Override
	public List<AreaInfo> getAreaInfoList() {
		boolean chainTaiwan = false;
		if (applicationConfig.getOpenIpCheck()) {
			chainTaiwan = isChainTaiwan(WebUtil.getIP());
		}
		List<AreaInfo> result = this.lambdaQuery().list();
		for (AreaInfo areaInfo : result) {
			if (chainTaiwan && "+886".equals(areaInfo.getCode())) {
				areaInfo.setChineseName("中國台灣");
			}
		}
		return result;
	}

	/**
	 * 是否中國台灣
	 * @param ipAddress
	 * @return
	 */
	public boolean isChainTaiwan(String ipAddress) {
		String address = getIpAddress(ipAddress);
		// TODO 中国 台湾省
		if (StringUtils.contains(address, "中国") && !StringUtils.contains(address, "台湾省")) {
			return true;
		}
		return false;
	}

	/**
	 * 獲取IP真實地址
	 * @param ipAddress
	 * @return
	 */
	private String getIpAddress(String ipAddress) {
		try {
			String ipAddressUrl = applicationConfig.getIpAddressUrl();
			String url = PlaceholderUtil.getDefaultResolver().resolve(ipAddressUrl, ipAddress);
			Document document = Jsoup.connect(url).timeout(10000).get();
			Element address = document.getElementById("tab0_address");
			String text = address.text();
			log.info("IP：{},真實地址：{}", ipAddress, text);
			return text;
		} catch (IOException e) {
			e.printStackTrace();
		}
		return StringPool.EMPTY;
	}
}
