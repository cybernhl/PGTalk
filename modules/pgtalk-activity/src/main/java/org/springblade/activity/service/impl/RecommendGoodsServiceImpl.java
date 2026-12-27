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
package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.im.activity.entity.RecommendGoods;
import org.springblade.im.mapper.RecommendGoodsMapper;
import org.springblade.activity.service.IRecommendGoodsService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 推荐商品 服务实现类
 *
 * @author BladeX
 * @since 2021-05-10
 */
@Service
public class RecommendGoodsServiceImpl extends ServiceImpl<RecommendGoodsMapper, RecommendGoods> implements IRecommendGoodsService {

	@Override
	public List<RecommendGoods> getRecommendGoodsList() {
		return this.lambdaQuery()
			.select(RecommendGoods::getGoodsName, RecommendGoods::getGoodsUrl, RecommendGoods::getPrice, RecommendGoods::getThumbnails)
			.eq(RecommendGoods::getStatus, IsEnable.enabled.getCode())
			.orderByAsc(RecommendGoods::getSort).last("Limit 20").list();
	}
}
