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

import org.springblade.im.operation.entity.ComplaintRecord;
import org.springblade.im.operation.vo.ComplaintRecordVO;
import org.springblade.im.mapper.ComplaintRecordMapper;
import org.springblade.im.service.IComplaintRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;
import java.util.Map;

/**
 * 投诉记录 服务实现类
 *
 * @author BladeX
 * @since 2020-08-20
 */
@Service
public class ComplaintRecordServiceImpl extends ServiceImpl<ComplaintRecordMapper, ComplaintRecord> implements IComplaintRecordService {

	@Override
	public IPage<ComplaintRecordVO> selectComplaintRecordPage(IPage<ComplaintRecordVO> page, ComplaintRecordVO complaintRecord) {
		return page.setRecords(baseMapper.selectComplaintRecordPage(page, complaintRecord));
	}

	@Override
	public int[] selectComplaintRecordCount() {
		int[] recordCount = new int[2];
		List<Map<String, Object>> list = baseMapper.selectComplaintRecordCount();
		for (Map<String, Object> map : list) {
			int count = Integer.parseInt(map.get("count").toString());
			int destType = Integer.parseInt(map.get("destType").toString());
			if (destType == 1 || destType == 2) {
				recordCount[0] = recordCount[0] + count;
			} else if (destType == 3 || destType == 4) {
				recordCount[1] = recordCount[1] + count;
			}
		}
		return recordCount;
	}
}
