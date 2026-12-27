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
package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.HoldingCurrencyCashBackRecord;
import org.springblade.im.excel.HoldingCurrencyCashBackRecordExcelVo;
import org.springblade.im.activity.vo.HoldingCurrencyCashBackRecordVO;

import java.util.List;

/**
 * 持币返利记录表 Mapper 接口
 *
 * @author BladeX
 * @since 2020-06-12
 */
public interface HoldingCurrencyCashBackRecordMapper extends BaseMapper<HoldingCurrencyCashBackRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param holdingCurrencyCashBackRecord
	 * @return
	 */
	List<HoldingCurrencyCashBackRecordVO> selectHoldingCurrencyCashBackRecordPage(IPage page, HoldingCurrencyCashBackRecordVO holdingCurrencyCashBackRecord);

	/**
	 * 导出
	 * @param queryWrapper
	 * @return
	 */
    List<HoldingCurrencyCashBackRecordExcelVo> exportHoldingCurrencyCashBackRecord(@Param(Constants.WRAPPER) QueryWrapper<HoldingCurrencyCashBackRecord> queryWrapper);
}
