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
import org.springblade.im.activity.entity.GameActivityRecord;
import org.springblade.im.activity.vo.GameActivityRecordVO;
import org.springblade.im.excel.GameActivityRecordExcelVo;
import org.springblade.im.mapper.GameActivityRecordMapper;
import org.springblade.im.service.IGameActivityRecordService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 遊戲活动抽奖记录 服务实现类
 *
 * @author BladeX
 * @since 2022-11-01
 */
@Service
public class GameActivityRecordServiceImpl extends ServiceImpl<GameActivityRecordMapper, GameActivityRecord> implements IGameActivityRecordService {

	@Override
	public IPage<GameActivityRecordVO> selectGameActivityRecordPage(IPage<GameActivityRecordVO> page, GameActivityRecordVO gameActivityRecord) {
		return page.setRecords(baseMapper.selectGameActivityRecordPage(page, gameActivityRecord));
	}

    @Override
    public List<GameActivityRecordExcelVo> exportGameActivityRecord(Map<String, Object> gameActivityRecord) {
        return baseMapper.exportGameActivityRecord(Condition.getQueryWrapper(gameActivityRecord, GameActivityRecord.class));
    }
}
