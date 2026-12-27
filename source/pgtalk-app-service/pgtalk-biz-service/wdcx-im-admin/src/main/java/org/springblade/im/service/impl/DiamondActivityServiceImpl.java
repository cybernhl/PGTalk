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

import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.dto.DiamondActivityDTO;
import org.springblade.im.finance.entity.DiamondActivity;
import org.springblade.im.finance.entity.DiamondPurchaseProduct;
import org.springblade.im.finance.vo.DiamondActivityVO;
import org.springblade.im.mapper.DiamondActivityMapper;
import org.springblade.im.service.IDiamondActivityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.service.IDiamondPurchaseProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.DiamondActivityExcelVo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 鑽石活动 服务实现类
 *
 * @author BladeX
 * @since 2022-10-21
 */
@Service
public class DiamondActivityServiceImpl extends ServiceImpl<DiamondActivityMapper, DiamondActivity> implements IDiamondActivityService {

	@Autowired
	private IDiamondPurchaseProductService diamondPurchaseProductService;

	@Override
	public IPage<DiamondActivityVO> selectDiamondActivityPage(IPage<DiamondActivityVO> page, DiamondActivityVO diamondActivity) {
		return page.setRecords(baseMapper.selectDiamondActivityPage(page, diamondActivity));
	}

    @Override
    public List<DiamondActivityExcelVo> exportDiamondActivity(DiamondActivity diamondActivity) {
        return baseMapper.exportDiamondActivity(Condition.getQueryWrapper(diamondActivity));
    }

	@Override
	public DiamondActivityVO detail(DiamondActivity diamondActivity) {
		DiamondActivity detail = getOne(Condition.getQueryWrapper(diamondActivity));
		DiamondActivityVO diamondActivityVO = new DiamondActivityVO();
		BeanUtil.copyProperties(detail, diamondActivityVO);
		List<DiamondPurchaseProduct> diamondPurchaseProductList = diamondPurchaseProductService.lambdaQuery().eq(DiamondPurchaseProduct::getActivityId, diamondActivity.getId()).list();
		diamondActivityVO.setDiamondPurchaseProductList(diamondPurchaseProductList);
		return diamondActivityVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean submitDiamondActivity(DiamondActivityDTO diamondActivityDTO) {
		List<DiamondPurchaseProduct> diamondPurchaseProductList = diamondActivityDTO.getDiamondPurchaseProductList();
		if (Func.isEmpty(diamondPurchaseProductList) || diamondPurchaseProductList.size() == 0) {
			return false;
		}
		boolean save = this.saveOrUpdate(diamondActivityDTO);
		if (!save) {
			return false;
		}
		return diamondPurchaseProductService.saveOrUpdateBatch(diamondPurchaseProductList.stream().peek(item -> item.setActivityId(diamondActivityDTO.getId())).collect(Collectors.toList()));
	}

}
