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
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.im.mapper.IndexQuickFeaturesMapper;
import org.springblade.im.operation.entity.IndexQuickFeatures;
import org.springblade.im.operation.entity.IndexQuickFeaturesCategory;
import org.springblade.operation.model.vo.AppQuickFeaturesVO;
import org.springblade.operation.model.dto.AppQuickFeaturesDTO;
import org.springblade.operation.service.IIndexQuickFeaturesService;
import org.springblade.operation.service.IndexQuickFeaturesCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 首頁快捷功能 服务实现类
 *
 * @author BladeX
 * @since 2021-12-20
 */
@Service
public class IndexQuickFeaturesServiceImpl extends ServiceImpl<IndexQuickFeaturesMapper, IndexQuickFeatures> implements IIndexQuickFeaturesService {

	@Autowired
	private IndexQuickFeaturesCategoryService indexQuickFeaturesCategoryService;

	@Override
	@Cacheable(cacheNames = "IndexModuleCache#86400", key = "'quick_features'", unless = "#result?.size() == 0")
	public List<AppQuickFeaturesVO> getIndexQuickFeaturesList() {
		List<IndexQuickFeatures> list = this.lambdaQuery()
			.eq(IndexQuickFeatures::getStatus, IsEnable.enabled.getCode())
			.eq(IndexQuickFeatures::getDisplayLocation,0)
			.orderByAsc(IndexQuickFeatures::getSort).orderByDesc(IndexQuickFeatures::getCreateTime).list();
		return list.stream().map(item -> {
			AppQuickFeaturesVO appQuickFeaturesVO = new AppQuickFeaturesVO();
			BeanUtil.copy(item, appQuickFeaturesVO);
			return appQuickFeaturesVO;
		}).collect(Collectors.toList());
	}

	@Override
	@Cacheable(cacheNames = "IndexModuleCache#86400", key = "'all_quick_features'", unless = "#result?.size() == 0")
	public List<AppQuickFeaturesDTO> getIndexQuickFeaturesCategoryList() {
		List<AppQuickFeaturesDTO> featuresDTOList = new ArrayList<>();
		//獲取分類信息
		List<IndexQuickFeaturesCategory> categoryList = indexQuickFeaturesCategoryService.getFeaturesCategoryList();
		categoryList.stream().forEach(item ->{
			AppQuickFeaturesDTO appQuickFeaturesDTO = new AppQuickFeaturesDTO();
			appQuickFeaturesDTO.setCateName(item.getCateName());
			//查詢
			List<IndexQuickFeatures>  ministryList = this.lambdaQuery().eq(IndexQuickFeatures::getStatus, IsEnable.enabled.getCode())
			.eq(IndexQuickFeatures::getAllServicesId, item.getId())
				.orderByAsc(IndexQuickFeatures::getSort)
				.orderByDesc(IndexQuickFeatures::getCreateTime).list();
			appQuickFeaturesDTO.setMinistryCateList(ministryList);
			featuresDTOList.add(appQuickFeaturesDTO);
		});
		return featuresDTOList;
	}
}
