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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.StoreProductCategoryExcelVo;
import org.springblade.im.mapper.StoreProductCategoryMapper;
import org.springblade.im.operation.dto.StoreProductCategoryDTO;
import org.springblade.im.operation.entity.StoreProduct;
import org.springblade.im.operation.entity.StoreProductCategory;
import org.springblade.im.operation.vo.StoreProductCategoryVO;
import org.springblade.im.service.IStoreProductCategoryService;
import org.springblade.im.service.IStoreProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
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
	public IPage<StoreProductCategoryVO> selectStoreProductCategoryPage(IPage<StoreProductCategoryVO> page, StoreProductCategoryVO storeProductCategory) {
		return page.setRecords(baseMapper.selectStoreProductCategoryPage(page, storeProductCategory));
	}

    @Override
    public List<StoreProductCategoryExcelVo> exportStoreProductCategory(StoreProductCategory storeProductCategory) {
        return baseMapper.exportStoreProductCategory(Condition.getQueryWrapper(storeProductCategory));
    }

	@Override
	public StoreProductCategoryVO detail(StoreProductCategory storeProductCategory) {
		StoreProductCategory detail = getOne(Condition.getQueryWrapper(storeProductCategory));
		StoreProductCategoryVO storeProductCategoryVO = new StoreProductCategoryVO();
		BeanUtil.copyProperties(detail, storeProductCategoryVO);
		List<StoreProduct> storeProducts = storeProductService.lambdaQuery().eq(StoreProduct::getCategoryId, storeProductCategory.getId()).list();
		storeProductCategoryVO.setProductList(storeProducts);
		return storeProductCategoryVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean submitStoreProductCategory(StoreProductCategoryDTO storeProductCategoryDTO) {
		List<StoreProduct> productList = storeProductCategoryDTO.getProductList();
		boolean isHot = storeProductCategoryDTO.getBizType() == 0;
		if (isHot) {
			if (Func.isEmpty(productList) || productList.size() == 0) {
				return false;
			}
		}
		boolean save = this.saveOrUpdate(storeProductCategoryDTO);
		if (save) {
			if (isHot) {
				if (Func.isNotEmpty(storeProductCategoryDTO.getId())) {
					Set<Long> produceIds = storeProductService.selectByCategoryId(storeProductCategoryDTO.getId());
					Set<Long> list = productList.stream().map(StoreProduct::getId).filter(Func::isNotEmpty).collect(Collectors.toSet());
					produceIds.removeAll(list);
					storeProductService.removeByIds(produceIds);
				}
				return storeProductService.saveOrUpdateBatch(productList.stream().peek(item -> item.setCategoryId(storeProductCategoryDTO.getId())).collect(Collectors.toList()));
			}
			return true;
		}
		return false;
	}
}
