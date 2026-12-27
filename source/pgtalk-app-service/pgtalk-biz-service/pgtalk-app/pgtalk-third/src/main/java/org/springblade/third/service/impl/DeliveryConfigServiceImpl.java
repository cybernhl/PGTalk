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
package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.mapper.DeliveryConfigMapper;
import org.springblade.im.third.entity.DeliveryConfig;
import org.springblade.system.cache.DictCache;
import org.springblade.system.entity.Dict;
import org.springblade.third.model.lalamove.LaLaMoveConstant;
import org.springblade.third.service.IDeliveryConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 外送服务配置 服务实现类
 *
 * @author BladeX
 * @since 2021-09-22
 */
@Service
public class DeliveryConfigServiceImpl extends ServiceImpl<DeliveryConfigMapper, DeliveryConfig> implements IDeliveryConfigService {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Override
	public Result<List<DeliveryConfig>> getDeliveryConfigList() {
		return Result.data(this.lambdaQuery().eq(DeliveryConfig::getStatus, IsEnable.enabled.getCode()).list());
	}

	/**
	 * 市場類型緩存
	 * @return
	 */
	@Override
	public Map<String, String> getMarketType() {
		Map<String, String> marketTypeCache = bladeStringRedis.hGetAll(LaLaMoveConstant.MARKET_TYPE_CACHE);
		if (Func.isNotEmpty(marketTypeCache)) {
			return marketTypeCache;
		}
		List<Dict> marketType = DictCache.getList("delivery_market_type");
		Map<String, String> cache = new HashMap<>();
		for (Dict dict : marketType) {
			cache.put(dict.getDictKey(), dict.getDictValue());
		}
		bladeStringRedis.hMset(LaLaMoveConstant.MARKET_TYPE_CACHE, cache);
		return cache;
	}
}
