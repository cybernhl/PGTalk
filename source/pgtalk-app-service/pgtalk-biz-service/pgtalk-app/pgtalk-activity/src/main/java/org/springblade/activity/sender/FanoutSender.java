package org.springblade.activity.sender;

import org.springblade.common.mq.JsonMsgProducer;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ConcertOrder;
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

	public void sendConcertPlaceOrderMsg(ConcertOrder concertOrder, Integer delayTime) {
		jsonMsgProducer.sendDelayMsg(Func.toJson(concertOrder), RabbitConstant.EXCHANGE_CANCEL_EXPIRED_CONCERT_ORDER, RabbitConstant.ROUTING_KEY_CANCEL_EXPIRED_CONCERT_ORDER, delayTime);
	}
}
