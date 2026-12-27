package org.springblade.live.sender;

import org.springblade.common.mq.JsonMsgProducer;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveRobotTask;
import org.springblade.live.model.LiveFinishMonitor;
import org.springblade.live.model.LiveRobotMessage;
import org.springblade.live.model.LiveRobotTaskMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2021/06/15 14:29
 */
@Component
public class FanoutSender {

	@Autowired
	private JsonMsgProducer jsonMsgProducer;

	public void sendLiveAnchorLeaveMsg(Long anchorId, Integer type, Integer delayTime) {
		jsonMsgProducer.sendDelayMsg(Func.toJson(new LiveFinishMonitor().setAnchorId(anchorId).setType(type)), RabbitConstant.EXCHANGE_LIVE_FINISH_MONITOR, RabbitConstant.ROUTING_KEY_LIVE_FINISH_MONITOR, delayTime);
	}

	public void sendLiveRobotMsg(LiveRobotMessage liveRobotMessage, Long recordId, Integer delayTime) {
		jsonMsgProducer.sendDelayMsg(Func.toJson(liveRobotMessage), RabbitConstant.EXCHANGE_LIVE_ROBOT_MESSAGE + recordId, RabbitConstant.ROUTING_KEY_LIVE_ROBOT_MESSAGE + recordId, delayTime);
	}

	public void sendLiveRobotDramaMsg(LiveRobotMessage liveRobotMessage, Long recordId, Integer delayTime) {
		jsonMsgProducer.sendDelayMsg(Func.toJson(liveRobotMessage), RabbitConstant.EXCHANGE_LIVE_ROBOT_DRAMA_MESSAGE + recordId, RabbitConstant.ROUTING_KEY_LIVE_ROBOT_DRAMA_MESSAGE + recordId, delayTime);
	}

	public void sendLiveRobotTaskMsg(Long anchorId, Long recordId, LiveRobotTask liveRobotTask, Integer delayTime) {
		jsonMsgProducer.sendDelayMsg(Func.toJson(new LiveRobotTaskMessage().setAnchorId(anchorId).setRecordId(recordId).setLiveRobotTask(liveRobotTask)), RabbitConstant.EXCHANGE_LIVE_ROBOT_TASKS, RabbitConstant.ROUTING_KEY_LIVE_ROBOT_TASKS, delayTime);
	}

	public void sendLiveRobotStopTaskMsg(Long anchorId, Long recordId, boolean stopDrama) {
		jsonMsgProducer.send(Func.toJson(new LiveRobotTaskMessage().setAnchorId(anchorId).setRecordId(recordId).setStopDrama(stopDrama)), RabbitConstant.EXCHANGE_LIVE_ROBOT_STOP_TASKS);
	}
}
