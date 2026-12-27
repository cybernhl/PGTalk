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

import org.springblade.im.activity.entity.ReligiousBlessingRecord;
import org.springblade.im.activity.vo.ReligiousBlessingRecordVO;
import org.springblade.im.mapper.ReligiousBlessingRecordMapper;
import org.springblade.im.service.IReligiousBlessingRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.ReligiousBlessingRecordExcelVo;

import java.util.List;

/**
 * 宗教祈福記錄 服务实现类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Service
public class ReligiousBlessingRecordServiceImpl extends ServiceImpl<ReligiousBlessingRecordMapper, ReligiousBlessingRecord> implements IReligiousBlessingRecordService {

	@Override
	public IPage<ReligiousBlessingRecordVO> selectReligiousBlessingRecordPage(IPage<ReligiousBlessingRecordVO> page, ReligiousBlessingRecordVO religiousBlessingRecord) {
		return page.setRecords(baseMapper.selectReligiousBlessingRecordPage(page, religiousBlessingRecord));
	}

    @Override
    public List<ReligiousBlessingRecordExcelVo> exportReligiousBlessingRecord(ReligiousBlessingRecord religiousBlessingRecord) {
        return baseMapper.exportReligiousBlessingRecord(Condition.getQueryWrapper(religiousBlessingRecord));
    }
}
