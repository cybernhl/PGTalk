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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.constant.RedisKeyConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.api.R;
import org.springblade.im.common.LiveDetectYellowStatus;
import org.springblade.im.common.UserStatus;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.entity.LiveDetectYellowRecord;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.vo.LiveDetectYellowRecordVO;
import org.springblade.im.mapper.LiveDetectYellowRecordMapper;
import org.springblade.im.service.ILiveDetectYellowRecordService;
import org.springblade.im.service.ILiveRoomService;
import org.springblade.im.util.AgoraUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *  服务实现类
 *
 * @author BladeX
 * @since 2021-05-19
 */
@Service
public class LiveDetectYellowRecordServiceImpl extends ServiceImpl<LiveDetectYellowRecordMapper, LiveDetectYellowRecord> implements ILiveDetectYellowRecordService {

	@Autowired
	private ILiveRoomService liveRoomService;

	@Autowired
	private AgoraUtil agoraUtil;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Override
	public IPage<LiveDetectYellowRecordVO> selectLiveDetectYellowRecordPage(IPage<LiveDetectYellowRecordVO> page, LiveDetectYellowRecordVO liveDetectYellowRecord) {
		return page.setRecords(baseMapper.selectLiveDetectYellowRecordPage(page, liveDetectYellowRecord));
	}

	@Override
	public R updateDetectYellow(LiveDetectYellowRecord liveDetectYellowRecord) {
		boolean update = this.updateById(liveDetectYellowRecord);
		if (update) {
			if (LiveDetectYellowStatus.禁播.getCode() == liveDetectYellowRecord.getStatus()) {
				liveRoomService.updateLiveRoom(new LiveRoom().setUserId(liveDetectYellowRecord.getAnchorId()).setUserStatus(UserStatus.DISABLED.getStatus()));
			}
			if (LiveDetectYellowStatus.反馈审核结果.getCode() == liveDetectYellowRecord.getStatus()) {
				agoraUtil.feedback(liveDetectYellowRecord.getRequestId(), liveDetectYellowRecord.getCheckSum(), liveDetectYellowRecord.getScene());
			}
		}
		return R.status(update);
	}

	@Override
	public R feedback(LiveDetectYellowRecord liveDetectYellowRecord) {
		agoraUtil.feedback(liveDetectYellowRecord.getRequestId(), liveDetectYellowRecord.getCheckSum(), liveDetectYellowRecord.getScene());
		return R.status(true);
	}

	@Override
	public void stopDetectYellow(String anchorId) {
		String key = RedisKeyConstant.LIVE_IDENTIFY_YELLOW.concat(anchorId);
		String result = bladeStringRedis.get(key);
		if (StringUtils.isBlank(result)) {
			return;
		}
		JSONObject jsonObject = JSONObject.parseObject(result);
		String resourceId = jsonObject.getString("resourceId");
		String sid = jsonObject.getString("sid");
		agoraUtil.stopReview(anchorId, AgoraConstant.DETECT_YELLOW, resourceId, sid);
		bladeStringRedis.del(key);
	}
}
