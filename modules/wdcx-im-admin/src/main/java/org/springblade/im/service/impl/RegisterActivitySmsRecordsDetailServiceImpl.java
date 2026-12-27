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
import org.springblade.im.activity.entity.RegisterActivitySmsRecordsDetail;
import org.springblade.im.activity.vo.RegisterActivitySmsRecordsDetailVO;
import org.springblade.im.mapper.RegisterActivitySmsRecordsDetailMapper;
import org.springblade.im.service.IRegisterActivitySmsRecordsDetailService;
import org.springframework.stereotype.Service;

/**
 * 簡訊記錄詳情 服务实现类
 *
 * @author BladeX
 * @since 2021-09-24
 */
@Service
public class RegisterActivitySmsRecordsDetailServiceImpl extends ServiceImpl<RegisterActivitySmsRecordsDetailMapper, RegisterActivitySmsRecordsDetail> implements IRegisterActivitySmsRecordsDetailService {

	@Override
	public IPage<RegisterActivitySmsRecordsDetailVO> selectRegisterActivitySmsRecordsDetailPage(IPage<RegisterActivitySmsRecordsDetailVO> page, RegisterActivitySmsRecordsDetailVO registerActivitySmsRecordsDetail) {
		return page.setRecords(baseMapper.selectRegisterActivitySmsRecordsDetailPage(page, registerActivitySmsRecordsDetail));
	}
}
