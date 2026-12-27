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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.dto.DiamondPurchaseProductDTO;
import org.springblade.im.finance.entity.DiamondPurchaseProduct;
import org.springblade.im.finance.vo.DiamondPurchaseProductVO;
import org.springblade.im.mapper.DiamondPurchaseProductMapper;
import org.springblade.im.service.IDiamondPurchaseProductService;
import org.springblade.im.util.MapUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 鑽石產品 服务实现类
 *
 * @author BladeX
 * @since 2021-06-22
 */
@Service
public class DiamondPurchaseProductServiceImpl extends ServiceImpl<DiamondPurchaseProductMapper, DiamondPurchaseProduct> implements IDiamondPurchaseProductService {

	@Override
	public IPage<DiamondPurchaseProductVO> selectDiamondPurchaseProductPage(IPage<DiamondPurchaseProductVO> page, DiamondPurchaseProductDTO diamondPurchaseProduct) throws Exception {
		QueryWrapper<DiamondPurchaseProductDTO> queryWrapper = getQueryWrapper(diamondPurchaseProduct);
		List<DiamondPurchaseProductVO> list = baseMapper.selectDiamondPurchaseProductPage(page, queryWrapper);
		return page.setRecords(list);
	}

	private QueryWrapper<DiamondPurchaseProductDTO> getQueryWrapper(DiamondPurchaseProductDTO diamondPurchaseProduct) throws Exception {
		QueryWrapper<DiamondPurchaseProductDTO> queryWrapper = Condition.getQueryWrapper(diamondPurchaseProduct);
		if (Func.isNotBlank(diamondPurchaseProduct.getStartTime())) {
			queryWrapper.ge("create_time", diamondPurchaseProduct.getStartTime());
		}
		if (Func.isNotBlank(diamondPurchaseProduct.getEndTime())) {
			queryWrapper.lt("create_time", diamondPurchaseProduct.getEndTime());
		}
		Map<String, String> map = MapUtils.convertObjectToMap(diamondPurchaseProduct, DiamondPurchaseProductDTO.class);
		map.remove("start_time");
		map.remove("end_time");
		return queryWrapper.allEq(map, false).eq("activity_id", 0).orderByDesc("id");
	}


}
