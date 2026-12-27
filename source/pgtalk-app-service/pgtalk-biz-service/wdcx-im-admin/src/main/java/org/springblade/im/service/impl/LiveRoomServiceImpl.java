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
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.constant.RedisKeyConstant;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.common.UserStatus;
import org.springblade.im.common.agora.token.RtcTokenBuilder;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.config.AgoraConfig;
import org.springblade.im.config.AliYunOssConfig;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.LiveRoomDTO;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.enums.LiveStatus;
import org.springblade.im.live.feign.ILiveClient;
import org.springblade.im.live.vo.LiveRoomVO;
import org.springblade.im.mapper.LiveRoomMapper;
import org.springblade.im.model.dto.AgoraPlayerDTO;
import org.springblade.im.service.ILiveRoomRecordService;
import org.springblade.im.service.ILiveRoomService;
import org.springblade.im.util.AgoraUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 直播间 服务实现类
 *
 * @author BladeX
 * @since 2021-01-19
 */
@Slf4j
@Service
public class LiveRoomServiceImpl extends ServiceImpl<LiveRoomMapper, LiveRoom> implements ILiveRoomService {

	@Autowired
	private BladeStringRedis bladeStringRedis;
	@Autowired
	private AgoraUtil agoraUtil;
	@Autowired
	private AgoraConfig agoraConfig;
	@Autowired
	private ILiveClient liveClient;
	@Autowired
	private AliYunOssConfig ossConfig;
	@Autowired
	private ILiveRoomRecordService liveRoomRecordService;

	public static final String LIVE_VIEWER = "live_viewer:";

	/**
	 * 魔法值
	 */
	public static final Long MIN = 0L;

	public static final Long MAX = 9_000_000_000_000L;

	@Override
	public IPage<LiveRoomVO> selectLiveRoomPage(IPage<LiveRoomVO> page, LiveRoomVO liveRoom) {
		return page.setRecords(baseMapper.selectLiveRoomPage(page, liveRoom));
	}

	@Override
	public IPage<LiveRoomVO> getRoomList(IPage<LiveRoomVO> page, LiveRoomDTO liveRoom) {
		QueryWrapper<LiveRoom> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.eq(Func.isNotEmpty(liveRoom.getUserId()), "a.user_id", liveRoom.getUserId())
			.eq(Func.isNotEmpty(liveRoom.getLiveClassifyId()), "a.live_classify_id", liveRoom.getLiveClassifyId())
			.eq(Func.isNotEmpty(liveRoom.getRoomType()), "a.room_type", liveRoom.getRoomType())
			.eq("a.live_status", YesNoEnum.是.getCode())
			.eq(Func.isNotEmpty(liveRoom.getRoomStatus()), "a.room_status", liveRoom.getRoomStatus())
			.between(Func.isNotEmpty(liveRoom.getStartTime()) && Func.isNotEmpty(liveRoom.getEndTime()),
				"a.create_time", liveRoom.getStartTime(), liveRoom.getEndTime())
			.orderByDesc("a.create_time")
		;
		List<LiveRoomVO> roomList = baseMapper.getRoomList(page, queryWrapper);
		for (LiveRoomVO liveRoomVO : roomList) {
			Long onlineViewerCount = getOnlineViewerCount(liveRoomVO.getUserId());
			liveRoomVO.setTotalViewer(onlineViewerCount);
			liveRoomVO.setIncome(liveRoomVO.getRewardMoney());
			liveRoomVO.setShareScreenStatus(getShareScreenStatus(liveRoomVO.getUserId()));
			liveRoomVO.setYellowDetectionStatus(getYellowDetectionStatus(liveRoomVO.getUserId()));
		}
		return page.setRecords(roomList);
	}

	/**
	 * 鉴黄状态
	 *
	 * @param anchorId
	 * @return
	 */
	public Boolean getYellowDetectionStatus(Long anchorId) {
		String key = RedisKeyConstant.LIVE_IDENTIFY_YELLOW + anchorId;
		return Func.isNotBlank(bladeStringRedis.get(key));
	}

	/**
	 * 投屏状态
	 *
	 * @param anchorId
	 * @return
	 */
	public Boolean getShareScreenStatus(Long anchorId) {
		String key = RedisKeyConstant.LIVE_SHARE_SCREEN + anchorId;
		return Func.isNotBlank(bladeStringRedis.get(key));
	}

	/**
	 * 实时在线观众数量
	 */
	public Long getOnlineViewerCount(Long liveId) {
		return bladeStringRedis.zCount(LIVE_VIEWER + liveId, MIN, MAX);
	}

	@Override
	public R updateLiveRoom(LiveRoom liveRoom) {
		LiveRoom room = this.lambdaQuery().eq(LiveRoom::getUserId, liveRoom.getUserId()).one();
		if (Func.isEmpty(room)) {
			return R.status(false);
		}
		Integer userStatus = liveRoom.getUserStatus();
		room.setUserStatus(userStatus);
		room.setOpenDetectYellow(liveRoom.getOpenDetectYellow());
		room.setUpdateTime(LocalDateTime.now());
		room.setOperator(AuthUtil.getUserName());
		boolean flag = updateById(room);
		if (flag) {
			if (UserStatus.DISABLED.getStatus() == userStatus) {
				liveClient.sendLiveAuditNotice(room.getUserId(), 2, "違反直播協議，直播賭博相關內容", IMConstants.UPDATE_LIVE_STATUS);
			} else {
				liveClient.sendLiveAuditNotice(room.getUserId(), 1, "", IMConstants.UPDATE_LIVE_STATUS);
			}
		}
		return R.status(flag);
	}

	@Override
	public R updateUserStatus(Long userId, Integer userStatus) {
		LiveRoom liveRoom = new LiveRoom();
		liveRoom.setUserId(userId);
		liveRoom = baseMapper.selectOne(new QueryWrapper<>(liveRoom));
		liveRoom.setUserStatus(userStatus);
		return R.status(updateById(liveRoom));
	}

	@Override
	@RedisLock(value = "ShareScreenLock:", param = "#agoraPlayerDTO.player.channelName")
	public R shareScreen(AgoraPlayerDTO agoraPlayerDTO) {
		AgoraPlayerDTO.Player player = agoraPlayerDTO.getPlayer();
		int uid = Func.toInt(AgoraConstant.LIVE_SCREEN);
		player.setUid(uid);
		String channelName = player.getChannelName();
		R stopShareScreen = stopShareScreen(Func.toLong(channelName));
		if (!stopShareScreen.isSuccess()) {
			return stopShareScreen;
		}
		player.setToken(buildRtcToken(channelName, String.valueOf(uid)));
		player.setChannelName(AgoraConstant.LIVE + channelName);
		String data = agoraUtil.shareScreen(agoraPlayerDTO);
		if (Func.isBlank(data)) {
			return R.fail("投屏失敗");
		}
		bladeStringRedis.setEx(RedisKeyConstant.LIVE_SHARE_SCREEN + channelName, data, TimeUnit.HOURS.toSeconds(24));
		// 重置錄屏對象
//		screenRecording(channelName);
		return R.data(data);
	}

	/**
	 * 投屏錄製
	 *
	 * @param anchorId
	 */
	@Override
	public R screenRecording(String anchorId) {
		Long lastLiveRecordId = Func.toLong(bladeStringRedis.get("lastLiveRecord:" + anchorId), 0);
		if (lastLiveRecordId == 0) {
			return R.fail("獲取直播記錄失敗");
		}
		String key = RedisKeyConstant.LIVE_RECORDING.concat(lastLiveRecordId.toString());
		String result = bladeStringRedis.get(key);
		if (StringUtils.isBlank(result)) {
			return R.fail("錄屏尚未開啟");
		}
		log.info("直播投屏，結束之前錄屏狀態==={}", anchorId);
		JSONObject jsonObject = JSONObject.parseObject(result);
		boolean stopRecording = agoraUtil.stopRecording(anchorId, AgoraConstant.CLOUD_RECORDING, jsonObject.getString("resourceId"), jsonObject.getString("sid"));
		if (stopRecording) {
			String resourceId = agoraUtil.acquireResourceId(anchorId, AgoraConstant.CLOUD_RECORDING);
			String sid = agoraUtil.startRecording(anchorId, AgoraConstant.LIVE_SCREEN, AgoraConstant.CLOUD_RECORDING, resourceId, lastLiveRecordId);
			if (StringUtils.isAnyBlank(resourceId, sid)) {
				return R.fail("聲網開啟錄屏失敗");
			}
			JSONObject recording = new JSONObject();
			recording.put("resourceId", resourceId);
			recording.put("sid", sid);
			bladeStringRedis.setEx(key, recording.toJSONString(), TimeUnit.HOURS.toSeconds(24));
			log.info("直播投屏重新開啟錄屏==={}", anchorId);
			// 更新录屏播放地址
			Map<String, Object> params = Maps.newHashMap();
			params.put("sid", sid);
			params.put("anchorId", anchorId);
			params.put("channel", AgoraConstant.LIVE + anchorId);
			params.put("recordId", lastLiveRecordId);
			String tempUrl = ossConfig.getCdnUrl() + "/" + ossConfig.getPrefix() + "/agora/recording/${anchorId}/${recordId}/${sid}_${channel}.m3u8";
			String recordingUrl = PlaceholderUtil.getDefaultResolver().resolveByMap(tempUrl, params);
			String recordingSize = agoraConfig.getLiveVideoWide() + "*" + agoraConfig.getLiveVideoHigh();
			liveRoomRecordService.update(Wrappers.<LiveRoomRecord>lambdaUpdate().set(LiveRoomRecord::getRecordingUrl, recordingUrl).eq(LiveRoomRecord::getId, lastLiveRecordId).set(LiveRoomRecord::getRecordingSize, recordingSize));
			return R.status(true);
		}
		return R.fail("重置錄屏失敗");
	}

	@Override
	public R stopShareScreen(Long anchorId) {
		String key = RedisKeyConstant.LIVE_SHARE_SCREEN + anchorId;
		String result = bladeStringRedis.get(key);
		if (Func.isNotBlank(result)) {
			try {
				agoraUtil.stopShareScreen(result);
			} catch (Exception e) {
				log.error("停止屏幕分享異常：{}", e.getMessage());
			}
			bladeStringRedis.del(key);
		}
		return R.status(true);
	}

	/**
	 * RTC授权
	 *
	 * @param anchorId
	 * @return
	 */
	private String buildRtcToken(String anchorId, String userId) {
		try {
			String key = "LiveRtcToken:" + anchorId + StringPool.COLON + userId;
			String userToken = bladeStringRedis.get(key);
			if (Func.isNotBlank(userToken)) {
				return userToken;
			}
			RtcTokenBuilder token = new RtcTokenBuilder();
			String result = token.buildTokenWithUserAccount(agoraConfig.getAppId(), agoraConfig.getAppCertificate(),
				AgoraConstant.LIVE + anchorId, userId, RtcTokenBuilder.Role.Role_Subscriber, 0);
			bladeStringRedis.setEx(key, result, TimeUnit.HOURS.toSeconds(23));
			return result;
		} catch (Exception e) {
			return "";
		}
	}

	/**
	 * 關閉直播間
	 *
	 * @param liveId
	 * @return
	 */
	@Override
	public R stopLiveRoom(Long liveId) {
		//直接提出
		String kicking = agoraUtil.kicking(liveId, 0);
		if (kicking != null){
			return R.success("操作成功");
		}
		return R.fail("操作失敗");
	}

	@Override
	public R updateDetectYellow(LiveRoom liveRoom) {
		LiveRoom room = this.lambdaQuery().eq(LiveRoom::getUserId, liveRoom.getUserId()).one();
		if (Func.isEmpty(room)) {
			return R.status(false);
		}
		Integer openDetectYellow = liveRoom.getOpenDetectYellow();
		room.setOpenDetectYellow(openDetectYellow);
		room.setUpdateTime(LocalDateTime.now());
		room.setOperator(AuthUtil.getUserName());
		boolean flag = updateById(room);
		if (flag) {
			if (YesNoEnum.是.getCode().equals(openDetectYellow)) {
				bladeStringRedis.sRem(RedisKeyConstant.CLOSED_DETECT_YELLOW, liveRoom.getUserId().toString());
			} else {
				bladeStringRedis.sAdd(RedisKeyConstant.CLOSED_DETECT_YELLOW, liveRoom.getUserId().toString());
			}
		}
		return R.status(flag);
	}

	@Override
	public List<Long> getOpenLiveAnchorIds() {
		return this.lambdaQuery()
			.eq(LiveRoom::getLiveStatus, LiveStatus.LIVING.getStatus())
			.eq(LiveRoom::getUserStatus, org.springblade.im.live.enums.UserStatus.NORMAL.getStatus())
			.list().stream().map(LiveRoom::getUserId).collect(Collectors.toList());
	}
}
