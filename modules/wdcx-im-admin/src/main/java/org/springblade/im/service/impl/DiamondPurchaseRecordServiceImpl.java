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
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.DiamondPurchaseRecordExcelVo;
import org.springblade.im.finance.dto.DiamondPurchaseRecordDTO;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.enums.PayModelEnums;
import org.springblade.im.finance.feign.IDiamondClient;
import org.springblade.im.finance.vo.DiamondPurchaseRecordVO;
import org.springblade.im.mapper.DiamondPurchaseRecordMapper;
import org.springblade.im.service.IDiamondPurchaseRecordService;
import org.springblade.system.cache.DictCache;
import org.springblade.system.entity.Dict;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 购买钻石记录 服务实现类
 *
 * @author BladeX
 * @since 2021-06-22
 */
@Service
public class DiamondPurchaseRecordServiceImpl extends ServiceImpl<DiamondPurchaseRecordMapper, DiamondPurchaseRecord> implements IDiamondPurchaseRecordService {

	@Autowired
	private IDiamondClient diamondClient;

	@Override
	public IPage<DiamondPurchaseRecordVO> selectDiamondPurchaseRecordPage(IPage<DiamondPurchaseRecordVO> page, DiamondPurchaseRecordDTO diamondPurchaseRecord) throws Exception {
		QueryWrapper<DiamondPurchaseRecordDTO> queryWrapper = getQueryWrapper(diamondPurchaseRecord);
		return page.setRecords(baseMapper.selectDiamondPurchaseRecordPage(page, queryWrapper));
	}

	@Override
	public List<DiamondPurchaseRecordExcelVo> exportDiamondPurchaseRecord(DiamondPurchaseRecordDTO diamondPurchaseRecordDTO) throws Exception {
		QueryWrapper<DiamondPurchaseRecordDTO> queryWrapper = getQueryWrapper(diamondPurchaseRecordDTO);
		List<DiamondPurchaseRecordExcelVo> list = baseMapper.selectDiamondPurchaseRecordList(queryWrapper);
		//獲取字典數據
		List<Dict> paymodelType = DictCache.getList("paymodel_type");
		Map<String, String> dictMap = paymodelType.stream().collect(Collectors.toMap(Dict::getDictKey, Dict::getDictValue));
		list.forEach(recordExcelVo -> {
			if ("1".equals(recordExcelVo.getStatus())) {
				recordExcelVo.setStatus("成功");
			}
			recordExcelVo.setPayModel(dictMap.get(recordExcelVo.getPayModel()));
		});
		return list;
	}

	private QueryWrapper<DiamondPurchaseRecordDTO> getQueryWrapper(DiamondPurchaseRecordDTO diamondPurchaseRecord) throws Exception {
		QueryWrapper<DiamondPurchaseRecordDTO> queryWrapper = Condition.getQueryWrapper(diamondPurchaseRecord);
		queryWrapper.eq("dest_type", 0);
		queryWrapper.and(item -> item.or(item1 -> item1.eq("d.status", 1).in("d.pay_model", 1,2,3,4,5)).or(item2 -> item2.eq("d.pay_model", PayModelEnums.虛擬賬號.getValue()).in("d.status", 0, 1)));
		queryWrapper.eq(Func.isNotEmpty(diamondPurchaseRecord.getUserId()), "d.user_id", diamondPurchaseRecord.getUserId());
		queryWrapper.eq(Func.isNotEmpty(diamondPurchaseRecord.getFlowId()), "d.flow_id", diamondPurchaseRecord.getFlowId());
		queryWrapper.eq(Func.isNotEmpty(diamondPurchaseRecord.getPurchaseOrderNumber()), "d.purchase_order_number", diamondPurchaseRecord.getPurchaseOrderNumber());
		queryWrapper.eq(Func.isNotEmpty(diamondPurchaseRecord.getAppType()), "d.app_type", diamondPurchaseRecord.getAppType());
		queryWrapper.eq(Func.isNotEmpty(diamondPurchaseRecord.getPayModel()), "d.pay_model", diamondPurchaseRecord.getPayModel());
		if (Func.isNotBlank(diamondPurchaseRecord.getStartTime())) {
			queryWrapper.ge("d.create_time", diamondPurchaseRecord.getStartTime());
		}
		if (Func.isNotBlank(diamondPurchaseRecord.getEndTime())) {
			queryWrapper.lt("d.create_time", diamondPurchaseRecord.getEndTime());
		}
		return queryWrapper.orderByDesc("d.id");
	}

	@Override
	public R reviewOrder(DiamondPurchaseRecord diamondPurchaseRecord) {
		if (diamondPurchaseRecord.getStatus() == 1) {
			return diamondClient.diamondCreditCardPaySuccess(diamondPurchaseRecord);
		}
		return R.status(this.updateById(diamondPurchaseRecord));
	}

}
