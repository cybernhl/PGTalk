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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.mapper.StoreProductCategoryMapper;
import org.springblade.im.operation.entity.StoreProductCategory;
import org.springblade.operation.model.vo.ProductCategoryListVO;
import org.springblade.operation.service.IStoreProductCategoryService;
import org.springblade.operation.service.IStoreProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商城商品類目管理 服务实现类
 *
 * @author BladeX
 * @since 2022-11-10
 */
@Service
public class StoreProductCategoryServiceImpl extends ServiceImpl<StoreProductCategoryMapper, StoreProductCategory> implements IStoreProductCategoryService {

	@Autowired
	private IStoreProductService storeProductService;

	@Override
	@Cacheable(cacheNames = "StoreProductCategoryListCache#86400", key = "#pageDTO.pageNo")
	public PgPage<ProductCategoryListVO> getStoreProductCategoryList(PageDTO pageDTO) {
		Page<StoreProductCategory> page = this.lambdaQuery().eq(StoreProductCategory::getBizType, 1)
			.eq(StoreProductCategory::getStatus, IsEnable.enabled.getCode())
			.orderByAsc(StoreProductCategory::getSort)
			.page(new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize()));
		List<StoreProductCategory> pageRecords = page.getRecords();
		List<ProductCategoryListVO> categoryList = pageRecords.stream().map(item -> {
			ProductCategoryListVO productCategoryListVO = new ProductCategoryListVO();
			productCategoryListVO.setId(item.getId());
			productCategoryListVO.setName(item.getName());
			productCategoryListVO.setLinkUrl(item.getLinkUrl());
			productCategoryListVO.setIcon(item.getIcon());
			return productCategoryListVO;
		}).collect(Collectors.toList());
		return PgPage.of(new Page<ProductCategoryListVO>(pageDTO.getPageNo(), pageDTO.getPageSize()).setRecords(categoryList));
	}

	@Override
	@Cacheable(cacheNames = "HotStoreProductCategoryListCache#86400")
	public List<ProductCategoryListVO> getHotStoreProductCategoryList(Integer limit) {
		return this.lambdaQuery().eq(StoreProductCategory::getBizType, 0)
			.eq(StoreProductCategory::getStatus, IsEnable.enabled.getCode())
			.orderByAsc(StoreProductCategory::getSort)
			.last("Limit " + limit).list().stream().map(item -> {
			ProductCategoryListVO productCategoryListVO = new ProductCategoryListVO();
			productCategoryListVO.setId(item.getId());
			productCategoryListVO.setName(item.getName());
			productCategoryListVO.setLinkUrl(item.getLinkUrl());
			productCategoryListVO.setIcon(item.getIcon());
			productCategoryListVO.setProducts(storeProductService.getStoreProductList(item.getId()));
			return productCategoryListVO;
		}).collect(Collectors.toList());
	}
}
