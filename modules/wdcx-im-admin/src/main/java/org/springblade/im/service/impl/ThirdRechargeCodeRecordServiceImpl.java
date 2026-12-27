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

import org.springblade.im.third.entity.ThirdRechargeCodeRecord;
import org.springblade.im.third.vo.ThirdRechargeCodeRecordVO;
import org.springblade.im.mapper.ThirdRechargeCodeRecordMapper;
import org.springblade.im.service.IThirdRechargeCodeRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.ThirdRechargeCodeRecordExcelVo;

import java.util.List;

/**
 * 儲值碼儲值記錄 服务实现类
 *
 * @author BladeX
 * @since 2022-10-20
 */
@Service
public class ThirdRechargeCodeRecordServiceImpl extends ServiceImpl<ThirdRechargeCodeRecordMapper, ThirdRechargeCodeRecord> implements IThirdRechargeCodeRecordService {

	@Override
	public IPage<ThirdRechargeCodeRecordVO> selectThirdRechargeCodeRecordPage(IPage<ThirdRechargeCodeRecordVO> page, ThirdRechargeCodeRecordVO thirdRechargeCodeRecord) {
		return page.setRecords(baseMapper.selectThirdRechargeCodeRecordPage(page, thirdRechargeCodeRecord));
	}

    @Override
    public List<ThirdRechargeCodeRecordExcelVo> exportThirdRechargeCodeRecord(ThirdRechargeCodeRecord thirdRechargeCodeRecord) {
        return baseMapper.exportThirdRechargeCodeRecord(Condition.getQueryWrapper(thirdRechargeCodeRecord));
    }
}
