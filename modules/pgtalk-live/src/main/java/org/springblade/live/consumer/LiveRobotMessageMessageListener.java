package org.springblade.live.consumer;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.AgoraMessageDTO;
import org.springblade.im.live.enums.LiveMessageType;
import org.springblade.im.live.enums.RobotMessageType;
import org.springblade.im.live.vo.AgoraMessagePayload;
import org.springblade.live.cache.LiveRobotCacheManager;
import org.springblade.live.config.agora.AgoraUtil;
import org.springblade.live.model.LiveRobotMessage;
import org.springblade.live.service.ILiveRoomAdminService;
import org.springblade.live.service.LiveRoomService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.listener.api.ChannelAwareMessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 直播機器人消息
 *
 * @author Tyd
 * @date 2022/04/22 16:36
 */
@Slf4j
@Service
public class LiveRobotMessageMessageListener implements ChannelAwareMessageListener {

	@Autowired
	private AgoraUtil agoraUtil;
	@Autowired
	private LiveRoomService liveRoomService;

	@Autowired
	private ILiveRoomAdminService liveRoomAdminService;

	@Autowired
	private LiveRobotCacheManager liveRobotCacheManager;

	@Override
	public void onMessage(Message message, Channel channel) {
		String body = new String(message.getBody());
		LiveRobotMessage liveRobotMessage = JSONObject.parseObject(body, LiveRobotMessage.class);
		RobotMessageType robotMessageType = RobotMessageType.getValue(liveRobotMessage.getMessageType());
		if (Func.isEmpty(robotMessageType)) {
			log.error("未知的機器人消息====={}", Func.toJson(liveRobotMessage));
			return;
		}
		log.info("主播：{}, 機器人：[ID：{}, 名字：{}, 頭像：{}]開始執行===={}", liveRobotMessage.getAnchorId(), liveRobotMessage.getUserId(), liveRobotMessage.getUserName(), liveRobotMessage.getHeadUrl(), robotMessageType.name());
		AgoraMessageDTO agoraMessageDTO = new AgoraMessageDTO();
		agoraMessageDTO.setChannel_name(AgoraConstant.LIVE + liveRobotMessage.getAnchorId());
		agoraMessageDTO.setEnable_historical_messaging(true);
		agoraMessageDTO.setPayload(Func.toJson(constructMessage(liveRobotMessage, robotMessageType)));
		agoraUtil.sendMessage(liveRobotMessage.getUserId(), agoraMessageDTO);
	}

	public AgoraMessagePayload constructMessage(LiveRobotMessage liveRobotMessage, RobotMessageType robotMessageType) {
		Long userId = liveRobotMessage.getUserId();
		Long anchorId = liveRobotMessage.getAnchorId();
		boolean liveAdmin = liveRoomAdminService.isLiveAdmin(userId, anchorId);
		int userRole = liveAdmin ? 1 : 0;
		switch (robotMessageType) {
			case Join:
				liveRoomService.updateAchievementValue(anchorId, userId, 0, userRole);
				return new AgoraMessagePayload()
					.setUserRole(userRole)
					.setUserId(userId)
					.setUserName(liveRobotMessage.getUserName())
					.setHeadUrl(liveRobotMessage.getHeadUrl())
					.setMessage("進入直播間")
					.setType(LiveMessageType.System.getMessageType())
					.setState(1);
			case Quit:
				liveRoomService.updateAchievementValue(anchorId, userId, 1, userRole);
				liveRobotCacheManager.deleteLiveRobotUser(anchorId, userId);
				return new AgoraMessagePayload()
					.setUserRole(userRole)
					.setUserId(userId)
					.setUserName(liveRobotMessage.getUserName())
					.setHeadUrl(liveRobotMessage.getHeadUrl())
					.setType(LiveMessageType.System.getMessageType())
					.setMessage("離開直播間")
					.setState(0);
			case Like:
				return new AgoraMessagePayload()
					.setUserRole(userRole)
					.setUserId(userId)
					.setUserName(liveRobotMessage.getUserName())
					.setHeadUrl(liveRobotMessage.getHeadUrl())
					.setType(LiveMessageType.Like.getMessageType())
					.setMessage("已按讚");
			default:
				return new AgoraMessagePayload()
					.setUserRole(userRole)
					.setUserId(userId)
					.setUserName(liveRobotMessage.getUserName())
					.setHeadUrl(liveRobotMessage.getHeadUrl())
					.setType(LiveMessageType.Chat.getMessageType())
					.setMessage(liveRobotMessage.getContent());
		}
	}


}
