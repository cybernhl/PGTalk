package org.springblade.live.consumer;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.enums.LiveStatus;
import org.springblade.im.live.enums.RoomStatus;
import org.springblade.live.config.agora.AgoraUtil;
import org.springblade.live.model.LiveFinishMonitor;
import org.springblade.live.service.LiveRoomService;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 監控直播結束消費者
 * @author Tyd
 * @date 2021/12/13 16:24
 */
@Slf4j
@Component
@RabbitListener(bindings = {@QueueBinding(
	value = @Queue(value = RabbitConstant.QUEUE_LIVE_FINISH_MONITOR),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_LIVE_FINISH_MONITOR,type = "x-delayed-message",arguments = {@Argument(name="x-delayed-type",value = "direct")}),
	key = {RabbitConstant.ROUTING_KEY_LIVE_FINISH_MONITOR})},
	concurrency = "2", ackMode = "AUTO"
)
public class LiveFinishMonitorConsumer {

	@Autowired
	private LiveRoomService liveRoomService;
	@Autowired
	private AgoraUtil agoraUtil;

	@RabbitHandler
	public void process(String msg) {
		LiveFinishMonitor liveFinishMonitor = JSONObject.parseObject(msg, LiveFinishMonitor.class);
		Long anchorId = liveFinishMonitor.getAnchorId();
		Integer type = liveFinishMonitor.getType();
		if (type == 0) {
			log.info("主播：{},直播監聽到期,開始處理", anchorId);
			LiveRoom liveRoom = liveRoomService.lambdaQuery()
				.eq(LiveRoom::getUserId, anchorId)
				.eq(LiveRoom::getRoomStatus, RoomStatus.REST.getStatus())
				.eq(LiveRoom::getLiveStatus, LiveStatus.LIVING.getStatus()).one();
			if (Func.isEmpty(liveRoom)) {
				log.info("主播：{},直播間狀態已變更,忽略", anchorId);
				return;
			}
		} else {
			log.info("主播：{}, 投屏直播監聽到期,開始處理結束直播", anchorId);
		}
		String kicking = agoraUtil.kicking(0, anchorId, 0);
		log.info("主播：{},執行踢退直播間操作==={}", anchorId, Func.isNotBlank(kicking));
	}
}
