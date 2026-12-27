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

import org.springblade.im.third.entity.CallTaxiRecord;
import org.springblade.im.third.vo.CallTaxiRecordVO;
import org.springblade.im.mapper.CallTaxiRecordMapper;
import org.springblade.im.service.ICallTaxiRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.CallTaxiRecordExcelVo;

import java.util.List;

/**
 * 大車隊叫車記錄 服务实现类
 *
 * @author BladeX
 * @since 2021-12-08
 */
@Service
public class CallTaxiRecordServiceImpl extends ServiceImpl<CallTaxiRecordMapper, CallTaxiRecord> implements ICallTaxiRecordService {

	@Override
	public IPage<CallTaxiRecordVO> selectCallTaxiRecordPage(IPage<CallTaxiRecordVO> page, CallTaxiRecordVO callTaxiRecord) {
		return page.setRecords(baseMapper.selectCallTaxiRecordPage(page, callTaxiRecord));
	}

    @Override
    public List<CallTaxiRecordExcelVo> exportCallTaxiRecord(CallTaxiRecord callTaxiRecord) {
        return baseMapper.exportCallTaxiRecord(Condition.getQueryWrapper(callTaxiRecord));
    }
}
