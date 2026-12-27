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
package org.springblade.im.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.entity.HoldingCurrencyCashBackRecord;
import org.springblade.im.excel.HoldingCurrencyCashBackRecordExcelVo;
import org.springblade.im.activity.vo.HoldingCurrencyCashBackRecordVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 持币返利记录表 服务类
 *
 * @author BladeX
 * @since 2020-06-12
 */
public interface IHoldingCurrencyCashBackRecordService extends IService<HoldingCurrencyCashBackRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param holdingCurrencyCashBackRecord
	 * @return
	 */
	IPage<HoldingCurrencyCashBackRecordVO> selectHoldingCurrencyCashBackRecordPage(IPage<HoldingCurrencyCashBackRecordVO> page, HoldingCurrencyCashBackRecordVO holdingCurrencyCashBackRecord);

	/**
	 * 生成返利记录
	 *
	 * @return
	 */
	R generateHoldingCurrencyRebates();

	/**
	 * 发放返利
	 * @return
	 */
	R grantHoldingCurrencyRebates();

	/**
	 * 導出
	 * @param queryWrapper
	 * @return
	 */
	List<HoldingCurrencyCashBackRecordExcelVo> exportHoldingCurrencyCashBackRecord(QueryWrapper<HoldingCurrencyCashBackRecord> queryWrapper);
}
