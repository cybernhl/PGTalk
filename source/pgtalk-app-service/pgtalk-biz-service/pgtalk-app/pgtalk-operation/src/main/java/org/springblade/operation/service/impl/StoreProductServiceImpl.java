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
import org.springblade.common.enums.IsEnable;
import org.springblade.im.mapper.StoreProductMapper;
import org.springblade.im.operation.entity.StoreProduct;
import org.springblade.operation.model.vo.ProductVO;
import org.springblade.operation.service.IStoreProductService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商城商品管理 服务实现类
 *
 * @author BladeX
 * @since 2022-11-10
 */
@Service
public class StoreProductServiceImpl extends ServiceImpl<StoreProductMapper, StoreProduct> implements IStoreProductService {

	@Override
	public List<ProductVO> getStoreProductList(Long categoryId) {
		return this.lambdaQuery().eq(StoreProduct::getCategoryId, categoryId)
			.eq(StoreProduct::getStatus, IsEnable.enabled.getCode())
			.orderByAsc(StoreProduct::getSort).orderByDesc(StoreProduct::getCreateTime).list()
			.stream().map(item -> {
				ProductVO productVO = new ProductVO();
				productVO.setId(item.getId());
				productVO.setName(item.getName());
				productVO.setLinkUrl(item.getLinkUrl());
				productVO.setIcon(item.getIcon());
				return productVO;
			}).collect(Collectors.toList());
	}
}
