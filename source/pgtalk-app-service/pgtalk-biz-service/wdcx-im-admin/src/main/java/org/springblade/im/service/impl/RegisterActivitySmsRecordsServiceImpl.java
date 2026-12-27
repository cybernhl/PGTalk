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
import org.springblade.im.activity.entity.RegisterActivitySmsRecords;
import org.springblade.im.activity.vo.RegisterActivitySmsRecordsVO;
import org.springblade.im.excel.RegisterActivitySmsRecordsExcelVO;
import org.springblade.im.mapper.RegisterActivitySmsRecordsMapper;
import org.springblade.im.service.IRegisterActivitySmsRecordsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 簡訊記錄 服务实现类
 *
 * @author BladeX
 * @since 2021-09-24
 */
@Service
public class RegisterActivitySmsRecordsServiceImpl extends ServiceImpl<RegisterActivitySmsRecordsMapper, RegisterActivitySmsRecords> implements IRegisterActivitySmsRecordsService {

	@Override
	public IPage<RegisterActivitySmsRecordsVO> selectRegisterActivitySmsRecordsPage(IPage<RegisterActivitySmsRecordsVO> page, RegisterActivitySmsRecordsVO registerActivitySmsRecords) {
		return page.setRecords(baseMapper.selectRegisterActivitySmsRecordsPage(page, registerActivitySmsRecords));
	}

	@Override
	@Transactional
	public RegisterActivitySmsRecords saveRegisterActivitySmsRecords(String name, String content, Integer sendCount) {
		RegisterActivitySmsRecords smsRecords = new RegisterActivitySmsRecords();
		smsRecords.setContent(content);
		smsRecords.setName(name);
		smsRecords.setSendCount(sendCount);
		save(smsRecords);
		return smsRecords;
	}


	@Override
	public List<RegisterActivitySmsRecordsExcelVO> exportRegisterActivitySmsRecords(RegisterActivitySmsRecords registerActivitySmsRecords) {
		return baseMapper.exportRegisterActivitySmsRecordsPage(Condition.getQueryWrapper(registerActivitySmsRecords));
	}

}
