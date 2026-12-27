package org.springblade.third.sender;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.JsonMsgProducer;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.activity.dto.LineRechargeVO;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.user.entity.ImUser;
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

	public void sendRechargeMsg(ImUser user) {
		jsonMsgProducer.send(JSONObject.toJSONString(user), RabbitConstant.EXCHANGE_RECHARGE);
	}

	public void sendCallTaxiMsg(String orderId, Integer delayTime) {
		jsonMsgProducer.sendDelayMsg(orderId, RabbitConstant.EXCHANGE_CALL_TAXI, RabbitConstant.ROUTING_KEY_CALL_TAXI, delayTime);
	}

	public void sendLinePresentationMsg(LineRechargeVO record){
		jsonMsgProducer.send(JSONObject.toJSONString(record), RabbitConstant.EXCHANGE_LINE_BUY_PRESENTATION);
	}
}
