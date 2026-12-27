package org.springblade.live.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.constant.RedisKeyConstant;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.AgoraMessageDTO;
import org.springblade.im.live.entity.LiveRobotTask;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.enums.LiveMessageType;
import org.springblade.im.live.enums.UserStatus;
import org.springblade.im.live.vo.AgoraMessagePayload;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.agora.enums.AgoraLiveScreencastEventType;
import org.springblade.live.agora.enums.AgoraRealTimeMessageEventType;
import org.springblade.live.agora.enums.AgoraSuggestion;
import org.springblade.live.agora.modle.AgoraCallbackVO;
import org.springblade.live.agora.modle.AgoraLiveScreencastMessageCallbackVO;
import org.springblade.live.agora.modle.AgoraMessageCallbackVO;
import org.springblade.live.agora.modle.AgoraRealTimeMessageCallbackVO;
import org.springblade.live.config.agora.AgoraConfig;
import org.springblade.live.config.agora.AgoraUtil;
import org.springblade.live.config.oss.AliYunOssConfig;
import org.springblade.live.sender.FanoutSender;
import org.springblade.live.service.*;
import org.springblade.live.utils.HmacSha;
import org.springblade.live.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 声网
 *
 * @author Tyd
 * @date 2021/03/19 9:51
 */
@Slf4j
@Service
public class AgoraServiceImpl implements AgoraService {

    @Autowired
    private AgoraUtil agoraUtil;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private LiveRoomService liveRoomService;
    @Autowired
    private AgoraConfig agoraConfig;
    @Autowired
    private VoiceChatRoomService voiceChatRoomService;
	@Autowired
	private BladeStringRedis bladeStringRedis;
	@Autowired
	private ILiveDetectYellowRecordService liveDetectYellowRecordService;
	@Autowired
	private AliYunOssConfig ossConfig;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private LiveRoomRecordService liveRoomRecordService;
	@Autowired
	private RetryTemplate retryTemplate;
	@Autowired
	private FanoutSender fanoutSender;
	@Autowired
	private ILiveRobotTaskService liveRobotTaskService;
	@Autowired
	private ILiveRoomAdminService liveRoomAdminService;
	@Autowired
	private DtpExecutor asyncTaskExecutor;

    @Override
    @Async
    public void startDetectYellow(String anchorId, Long recordId) {
        String resourceId = agoraUtil.acquireResourceId(anchorId, AgoraConstant.DETECT_YELLOW);
		String sid = agoraUtil.startReview(anchorId, AgoraConstant.DETECT_YELLOW, resourceId, recordId);
        if (StringUtils.isAnyBlank(resourceId, sid)) {
            return;
        }
		log.info("开启直播鉴黄监控==={}", anchorId);
		JSONObject jsonObject = new JSONObject();
        jsonObject.put("resourceId", resourceId);
        jsonObject.put("sid", sid);
        String key = RedisConstant.LIVE_IDENTIFY_YELLOW.concat(anchorId);
		bladeStringRedis.setEx(key, jsonObject.toJSONString(), TimeUnit.HOURS.toSeconds(24));
    }

    @Override
    @Async
    public void stopDetectYellow(String anchorId) {
        String key = RedisConstant.LIVE_IDENTIFY_YELLOW.concat(anchorId);
        String result = stringRedisTemplate.opsForValue().get(key);
        if (StringUtils.isBlank(result)) {
            return;
        }
		log.info("停止直播鉴黄监控==={}", anchorId);
		JSONObject jsonObject = JSONObject.parseObject(result);
        String resourceId = jsonObject.getString("resourceId");
        String sid = jsonObject.getString("sid");
        agoraUtil.stopReview(anchorId, AgoraConstant.DETECT_YELLOW, resourceId, sid);
		bladeStringRedis.del(key);
    }

	@Override
	@Async
	public void startRecording(String anchorId, Long recordId) {
		String resourceId = agoraUtil.acquireResourceId(anchorId, AgoraConstant.CLOUD_RECORDING);
		String sid = retryTemplate.execute(ctx -> {
			kong.unirest.json.JSONObject result = agoraUtil.startRecording(anchorId, AgoraConstant.CLOUD_RECORDING, resourceId, recordId);
			if (Func.isEmpty(result)) {
				log.error("主播：{},開啟錄屏失敗,執行重試", anchorId);
				throw new ServiceException(anchorId + "開啟錄屏失敗,重試");
			}
			String sidTemp = result.getString("sid");
			if (Func.isBlank(sidTemp) && result.has("code") && result.getInt("code") == 53) {
				Long lastFinishLiveRoomRecord = liveRoomRecordService.getLastFinishLiveRoomRecord(Func.toLong(anchorId));
				stopRecording(anchorId, lastFinishLiveRoomRecord);
				log.error("主播：{},上一個錄屏未結束,結束上一個錄屏==={}", anchorId, lastFinishLiveRoomRecord);
				throw new ServiceException(anchorId + "上一個錄屏未結束開啟錄屏失敗,重試");
			}
			return sidTemp;
		});
		if (StringUtils.isAnyBlank(resourceId, sid)) {
			return;
		}
		log.info("开启直播录屏==={}", anchorId);
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("resourceId", resourceId);
		jsonObject.put("sid", sid);
		String key = RedisConstant.LIVE_RECORDING.concat(recordId.toString());
		bladeStringRedis.setEx(key, jsonObject.toJSONString(), TimeUnit.HOURS.toSeconds(24));

		// 更新录屏播放地址
		Map<String, Object> params = Maps.newHashMap();
		params.put("sid",sid);
		params.put("anchorId",anchorId);
		params.put("channel",AgoraConstant.LIVE + anchorId);
		params.put("recordId",recordId);
		String tempUrl = ossConfig.getCdnUrl() + "/" + ossConfig.getPrefix() + "/agora/recording/${anchorId}/${recordId}/${sid}_${channel}.m3u8";
		String recordingSize = agoraConfig.getLiveVideoWide() + "*" + agoraConfig.getLiveVideoHigh();
		String recordingUrl = PlaceholderUtil.getDefaultResolver().resolveByMap(tempUrl, params);
		liveRoomRecordService.update(Wrappers.<LiveRoomRecord>lambdaUpdate().set(LiveRoomRecord::getRecordingUrl, recordingUrl).eq(LiveRoomRecord::getId, recordId).set(LiveRoomRecord::getRecordingSize,recordingSize));
	}

	@Override
	@Async
	public void stopRecording(String anchorId, Long recordId) {
		String key = RedisConstant.LIVE_RECORDING.concat(recordId.toString());
		String result = stringRedisTemplate.opsForValue().get(key);
		if (StringUtils.isBlank(result)) {
			return;
		}
		log.info("停止直播录屏==={}", anchorId);
		JSONObject jsonObject = JSONObject.parseObject(result);
		String resourceId = jsonObject.getString("resourceId");
		String sid = jsonObject.getString("sid");
		agoraUtil.stopRecording(anchorId, AgoraConstant.CLOUD_RECORDING, resourceId, sid);
		bladeStringRedis.del(key);
	}

	@Override
	@Async
	public void stopShareScreen(String anchorId) {
		String key = RedisKeyConstant.LIVE_SHARE_SCREEN + anchorId;
		String result = bladeStringRedis.get(key);
		if (Func.isNotBlank(result)) {
			log.info("停止屏幕分享==={}", anchorId);
			try {
				agoraUtil.stopShareScreen(result);
			} catch (Exception e) {
				log.error("停止屏幕分享異常：{}", e.getMessage());
			}
			bladeStringRedis.del(key);
		}
	}

    /**
     * 声网鉴黄是否开启严格模式
     *
     * @return
     */
    private boolean identifyYellowStrict() {
        String identifyYellowStrict = bladeStringRedis.get("AgoraIdentifyYellowStrict");
        return Boolean.parseBoolean(StringUtils.defaultIfBlank(identifyYellowStrict, "true"));
    }

    @Override
    public Result identifyYellowCallback(String params) {
        try {
            log.debug("声网鉴黄回调==={}", params);
            AgoraCallbackVO agoraCallbackVO = JSONObject.parseObject(params, AgoraCallbackVO.class);
            AgoraSuggestion agoraSuggestion = AgoraSuggestion.valueOf(agoraCallbackVO.getSuggestion());
			String channelName = agoraCallbackVO.getChannelName();
			log.debug("===主播:{}开启直播监听, 监听结果:{}===", channelName, agoraSuggestion.getValue());
            if (agoraSuggestion.isBlock(true)) {
				if (channelName.startsWith(AgoraConstant.LIVE)) {
					channelName = channelName.replace(AgoraConstant.LIVE, "");
				}
				Long anchorId = Func.toLong(channelName);
				String date = DateUtils.format(DateUtils.now(), "yyyyMMdd");
				String screenshot = ossConfig.getCdnUrl().concat(StringPool.SLASH + ossConfig.getPrefix()).concat("/agora/review").concat(StringPool.SLASH + anchorId).concat(StringPool.SLASH + date).concat(StringPool.SLASH + agoraCallbackVO.getObject());
				int banned = 2;
				// 若是關閉鑒黃 則不自動禁播
				int status = bladeStringRedis.sIsMember(RedisKeyConstant.CLOSED_DETECT_YELLOW, anchorId.toString()) ? 0 : banned;
				liveDetectYellowRecordService.saveLiveDetectYellowRecord(agoraCallbackVO.getRequestId(), anchorId, screenshot, agoraSuggestion.name(), agoraCallbackVO.getCallbackParam().getRecordId(), agoraCallbackVO.getChecksum(), agoraCallbackVO.getResults().getPorn().getScene(), params, status);
				if (status == banned) {
					log.info("===主播:{}涉及直播色情內容, 执行禁播===", anchorId);
					boolean updateLiveUserStatus = liveRoomService.updateLiveUserStatus(anchorId, IMConstants.ROBOT_NAME, UserStatus.DISABLED.getStatus());
					if (updateLiveUserStatus) {
						Long robotId = IMConstants.ROBOT_ID;
						ImUser robot = PGTalkUserCache.getImUser(robotId);
						ImMessage msg = msgFactory.liveNotice(robot, anchorId, banned, "違反直播協議，直播色情相關內容", 106);
						producerManger.sendForwardAndStoreMsg(msg, anchorId);
					}
				}
			}
        } catch (IllegalArgumentException e) {
            log.error("直播鉴黄回调处理异常:{}", e.getMessage(), e);
        }
        return Result.status(true);
    }

	@Override
	public Result realTimeMessageCallback(String params, String signature) {
		log.debug("声网实时消息回调:{}==={}", signature, params);
		String callbackSecret = agoraConfig.getCallbackSecret();
		String encrypt = HmacSha.hmacSha1(params, callbackSecret);
		if (!StringUtils.equals(signature, encrypt)) {
			return Result.fail("驗簽失敗");
		}
		AgoraMessageCallbackVO agoraCallbackVO = JSONObject.parseObject(params, AgoraMessageCallbackVO.class);
		if (messageDeduplication(agoraCallbackVO.getNoticeId(), params)) {
			return Result.fail("重複回調");
		}
		AgoraRealTimeMessageEventType eventType = AgoraRealTimeMessageEventType.getEnumByCode(agoraCallbackVO.getEventType());
		AgoraRealTimeMessageCallbackVO payload = agoraCallbackVO.getPayload().toJavaObject(AgoraRealTimeMessageCallbackVO.class);
		Long userId = payload.getUid();
		String channelName = payload.getChannelName()
			.replace(AgoraConstant.LIVE, "")
			.replace(AgoraConstant.VOICE_VIDEO, "")
			.replace(AgoraConstant.VOICE_CHAT, "");
		switch (eventType) {
			case USER_JOIN_CHANNEL_WITH_COMMUNICATION_MODE:
			case USER_LEAVE_CHANNEL_WITH_COMMUNICATION_MODE:
				if (payload.getChannelName().startsWith(AgoraConstant.VOICE_CHAT)) {
					log.info("声网[{}]回调,[通知ID:{}],[回调时间:{}] ===={}", eventType.getDescribe(), agoraCallbackVO.getNoticeId(), agoraCallbackVO.getNotifyMs(), JSON.toJSONString(payload));
					voiceChatRoomService.handlingVoiceChat(agoraCallbackVO.getEventType(), userId, channelName, payload.getTs());
				}
				break;
			case AUDIENCE_JOIN_CHANNEL:
				break;
			case AUDIENCE_LEAVE_CHANNEL:
				if (payload.getChannelName().startsWith(AgoraConstant.LIVE) && !AgoraConstant.isSkip(userId.toString()) && "2".equals(payload.getReason())) {
					log.info("声网[{}]回调,[通知ID:{}],[回调时间:{}]===={}", eventType.getDescribe(), agoraCallbackVO.getNoticeId(), agoraCallbackVO.getNotifyMs(), JSON.toJSONString(payload));
					handlingAudienceLeaving(payload, userId, channelName);
				}
				break;
			case BROADCASTER_JOIN_CHANNEL:
				if (userId.toString().equals(AgoraConstant.LIVE_SCREEN)) {
					log.info("====主播：{}開啟投屏====", channelName);
					asyncTaskExecutor.execute(() -> screenRecording(channelName));
					break;
				}
			case BROADCASTER_LEAVE_CHANNEL:
				if (channelName.equals(userId.toString())) {
					log.info("声网[{}]回调,[通知ID:{}],[回调时间:{}] ===={}", eventType.getDescribe(), agoraCallbackVO.getNoticeId(), agoraCallbackVO.getNotifyMs(), JSON.toJSONString(payload));
					liveRoomService.updateRestStatus(userId, eventType);
				}
				break;
			case CHANNEL_DESTROY:
				if (payload.getChannelName().startsWith(AgoraConstant.VOICE_VIDEO)) {
					log.info("声网[{}]回调,[通知ID:{}],[回调时间:{}]開始處理語音通話===={}", eventType.getDescribe(), agoraCallbackVO.getNoticeId(), agoraCallbackVO.getNotifyMs(), JSON.toJSONString(payload));
					handlingAbnormalHangup(channelName);
				}
				if (payload.getChannelName().startsWith(AgoraConstant.VOICE_CHAT)) {
					log.info("声网[{}]回调,[通知ID:{}],[回调时间:{}]開始處理聲聊===={}", eventType.getDescribe(), agoraCallbackVO.getNoticeId(), agoraCallbackVO.getNotifyMs(), JSON.toJSONString(payload));
					voiceChatRoomService.handlingVoiceChat(agoraCallbackVO.getEventType(), userId, channelName, payload.getTs());
				} else if (payload.getChannelName().startsWith(AgoraConstant.LIVE)) {
					userId = Long.parseLong(channelName);
					log.info("声网[{}]回调,[通知ID:{}],[回调时间:{}]開始處理直播===={}", eventType.getDescribe(), agoraCallbackVO.getNoticeId(), agoraCallbackVO.getNotifyMs(), JSON.toJSONString(payload));
					liveRoomService.handlingLive(userId);
				}
				break;
		}
		return Result.status(true);
	}

	/**
	 * 觀眾離開直播間
	 * @param payload
	 * @param userId
	 * @param channelName
	 */
	private void handlingAudienceLeaving(AgoraRealTimeMessageCallbackVO payload, Long userId, String channelName) {
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isNotEmpty(user)) {
			long liveId = Func.toLong(channelName);
			int userRole = liveRoomAdminService.isLiveAdmin(userId, liveId) ? 1 : 0;
			liveRoomService.updateAchievementValue(liveId, userId, 1, userRole);
			AgoraMessageDTO agoraMessageDTO = new AgoraMessageDTO();
			agoraMessageDTO.setChannel_name(payload.getChannelName());
			agoraMessageDTO.setEnable_historical_messaging(true);
			agoraMessageDTO.setPayload(Func.toJson(new AgoraMessagePayload()
				.setUserRole(userRole)
				.setUserId(userId)
				.setUserName(user.getNickName())
				.setHeadUrl(user.getHeadUrl())
				.setType(LiveMessageType.System.getMessageType())
				.setMessage("離開直播間")
				.setState(0)));
			agoraUtil.sendMessage(userId, agoraMessageDTO);
		}
	}

	/**
	 * 处理异常挂断
	 */
	private void handlingAbnormalHangup(String channelName) {
		String[] channel = Func.split(channelName, "_");
		String userId = channel[0];
		String destId = channel[1];
		String voiceVideoKey = "voice_video_calling";
		long result = bladeStringRedis.hDel(voiceVideoKey, userId, destId);
		log.info("{}与{}通话结束，清除通话状态====={}", userId, destId, result);
	}

	@Override
	public Result liveScreencastMessageCallback(String params, String signature) {
		log.debug("声网直播投屏回调:{}==={}", signature, params);
		String callbackSecret = agoraConfig.getLiveScreencastCallbackSecret();
		String encrypt = HmacSha.hmacSha1(params, callbackSecret);
		if (!StringUtils.equals(signature, encrypt)) {
			return Result.fail("驗簽失敗");
		}
		AgoraMessageCallbackVO agoraCallbackVO = JSONObject.parseObject(params, AgoraMessageCallbackVO.class);
		if (messageDeduplication(agoraCallbackVO.getNoticeId(), params)) {
			return Result.fail("重複回調");
		}
		AgoraLiveScreencastEventType eventType = AgoraLiveScreencastEventType.getEnumByCode(agoraCallbackVO.getEventType());
		AgoraLiveScreencastMessageCallbackVO payload = agoraCallbackVO.getPayload().toJavaObject(AgoraLiveScreencastMessageCallbackVO.class);
		String channelName = payload.getPlayer().getChannelName()
			.replace(AgoraConstant.LIVE, "")
			.replace(AgoraConstant.VOICE_VIDEO, "")
			.replace(AgoraConstant.VOICE_CHAT, "");
		if (AgoraLiveScreencastEventType.PLAYER_DESTROYED == eventType) {
			log.info("声网Player[{}]回调,[通知ID:{}],[回调时间:{}],[銷毀原因:{}]===={}", eventType.getDescribe(), agoraCallbackVO.getNoticeId(), agoraCallbackVO.getNotifyMs(), payload.getDestroyReason(), JSON.toJSONString(payload));
			bladeStringRedis.del(RedisKeyConstant.LIVE_SHARE_SCREEN + channelName);
			// TODO 投屏結束後不結束直播
//			fanoutSender.sendLiveAnchorLeaveMsg(Func.toLong(channelName), 1, Func.toInt(agoraConfig.getLiveScreencastMonitorTime().getSeconds()));
		} else {
			log.info("声网Player[{}]回调,[通知ID:{}],[回调时间:{}]===={}", eventType.getDescribe(), agoraCallbackVO.getNoticeId(), agoraCallbackVO.getNotifyMs(), JSON.toJSONString(payload));
		}
		return Result.status(true);
	}

	@Override
	@Async
	public void startLiveRobotTask(Long anchorId, Long recordId) {
		LiveRobotTask liveRobotTask = liveRobotTaskService.getLiveRobotTask(anchorId);
		if (Func.isEmpty(liveRobotTask)) {
			log.info("主播：{}未開通機器人任務", anchorId);
			return;
		}
		log.info("主播：{}, 記錄：{},開啟機器人任務====={}", anchorId, recordId, Func.toJson(liveRobotTask));
		Integer taskDelay = liveRobotTask.getTaskDelay();
		fanoutSender.sendLiveRobotTaskMsg(anchorId, recordId, liveRobotTask, Func.toInt(TimeUnit.MINUTES.toSeconds(taskDelay)));
	}

	/**
	 * 消息去重
	 *
	 * @author Tyd
	 * @date 2020/6/23 17:23
	 */
	public boolean messageDeduplication(String noticeId, String payload) {
		boolean success = false;
		try {
			String msgKey = "AgoraNoticeLock:" + noticeId;
			success = bladeStringRedis.getValueOps().setIfAbsent(msgKey, payload, Duration.ofSeconds(10));
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		return !success;
	}

	/**
	 * 重置錄屏對象
	 *
	 * @param anchorId
	 */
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
		JSONObject resources = JSONObject.parseObject(result);
		boolean stopRecording = agoraUtil.stopRecording(anchorId, AgoraConstant.CLOUD_RECORDING, resources.getString("resourceId"), resources.getString("sid"));
		if (stopRecording) {
			JSONObject recording = retryTemplate.execute(ctx -> {
				String resourceId = agoraUtil.acquireResourceId(anchorId, AgoraConstant.CLOUD_RECORDING);
				kong.unirest.json.JSONObject startRecording = agoraUtil.startRecording(anchorId, AgoraConstant.LIVE_SCREEN, AgoraConstant.CLOUD_RECORDING, resourceId, lastLiveRecordId);
				if (Func.isEmpty(startRecording)) {
					log.error("主播：{},開啟錄屏失敗,執行重試", anchorId);
					throw new ServiceException(anchorId + "開啟錄屏失敗,重試");
				}
				String sid = startRecording.getString("sid");
				if (Func.isBlank(sid) && startRecording.has("code") && startRecording.getInt("code") == 53) {
					log.error("主播：{},上一個錄屏任務尚未結束完成,繼續重試", anchorId);
					throw new ServiceException(anchorId + "上一個錄屏任務尚未結束完成,重試");
				}
				JSONObject jsonObject = new JSONObject();
				jsonObject.put("resourceId", resourceId);
				jsonObject.put("sid", sid);
				return jsonObject;
			});
			if (Func.isEmpty(recording)) {
				return R.fail("聲網開啟錄屏失敗");
			}
			bladeStringRedis.setEx(key, recording.toJSONString(), TimeUnit.HOURS.toSeconds(24));
			log.info("直播投屏重新開啟錄屏==={}", anchorId);
			// 更新录屏播放地址
			Map<String, Object> params = Maps.newHashMap();
			params.put("sid", recording.getString("sid"));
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
}
