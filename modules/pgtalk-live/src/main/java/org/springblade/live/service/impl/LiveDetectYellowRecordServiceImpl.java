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
package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.live.entity.LiveDetectYellowRecord;
import org.springblade.im.mapper.LiveDetectYellowRecordMapper;
import org.springblade.live.service.ILiveDetectYellowRecordService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 *  直播鉴黄服务实现类
 *
 * @author BladeX
 * @since 2021-05-19
 */
@Service
public class LiveDetectYellowRecordServiceImpl extends ServiceImpl<LiveDetectYellowRecordMapper, LiveDetectYellowRecord> implements ILiveDetectYellowRecordService {

	@Override
	public void saveLiveDetectYellowRecord(String requestId, Long anchorId, String screenshot, String suggestion, Long recordId, String checkSum, String scene, String callbackMessage, Integer status) {
		LiveDetectYellowRecord liveDetectYellowRecord = new LiveDetectYellowRecord();
		liveDetectYellowRecord.setRequestId(requestId);
		liveDetectYellowRecord.setAnchorId(anchorId);
		liveDetectYellowRecord.setScreenshot(screenshot);
		liveDetectYellowRecord.setSuggestion(suggestion);
		liveDetectYellowRecord.setStatus(status);
		liveDetectYellowRecord.setRecordId(recordId);
		liveDetectYellowRecord.setCheckSum(checkSum);
		liveDetectYellowRecord.setScene(scene);
		liveDetectYellowRecord.setCallbackMessage(callbackMessage);
		LocalDateTime now = LocalDateTime.now();
		liveDetectYellowRecord.setCreateTime(now);
		liveDetectYellowRecord.setUpdateTime(now);
		this.save(liveDetectYellowRecord);
	}

}
