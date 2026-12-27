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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.activity.entity.ActivityBuyCountRecord;
import org.springblade.im.excel.ActivityBuyCountRecordExcelVo;
import org.springblade.im.mapper.ActivityBuyCountRecordMapper;
import org.springblade.im.service.IActivityBuyCountRecordService;
import org.springblade.im.activity.vo.ActivityBuyCountRecordVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 活动购买次数记录 服务实现类
 *
 * @author BladeX
 * @since 2020-06-03
 */
@Service
public class ActivityBuyCountRecordServiceImpl extends ServiceImpl<ActivityBuyCountRecordMapper, ActivityBuyCountRecord> implements IActivityBuyCountRecordService {

	@Override
	public IPage<ActivityBuyCountRecordVO> selectActivityBuyCountRecordPage(IPage<ActivityBuyCountRecordVO> page, ActivityBuyCountRecordVO activityBuyCountRecord) {
		return page.setRecords(baseMapper.selectActivityBuyCountRecordPage(page, activityBuyCountRecord));
	}

	@Override
	public List<ActivityBuyCountRecordExcelVo> exportActivityBuyCountRecord(Wrapper<ActivityBuyCountRecord> queryWrapper) {
		return baseMapper.exportActivityBuyCountRecord(queryWrapper);
	}


}
