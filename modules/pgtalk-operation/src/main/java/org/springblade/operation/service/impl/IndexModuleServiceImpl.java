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
import org.springblade.im.mapper.IndexModuleMapper;
import org.springblade.im.operation.entity.IndexModule;
import org.springblade.operation.model.vo.AppModuleVO;
import org.springblade.operation.service.IIndexModuleService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 首頁模塊配置 服务实现类
 *
 * @author BladeX
 * @since 2021-12-20
 */
@Service
public class IndexModuleServiceImpl extends ServiceImpl<IndexModuleMapper, IndexModule> implements IIndexModuleService {

	@Override
	@Cacheable(cacheNames = "IndexModuleCache#86400", key = "#indexType", unless = "#result?.size() == 0")
	public List<AppModuleVO> getIndexModelList(Integer indexType) {
		List<IndexModule> list = this.lambdaQuery().eq(IndexModule::getIndexType, indexType).eq(IndexModule::getStatus, IsEnable.enabled.getCode()).orderByAsc(IndexModule::getSort).orderByAsc(IndexModule::getCreateTime).list();
		List<AppModuleVO> resultList = list.stream().map(item -> {
			AppModuleVO appModuleVO = new AppModuleVO();
			BeanUtil.copy(item, appModuleVO);
			return appModuleVO;
		}).collect(Collectors.toList());
		return resultList;
	}
}
