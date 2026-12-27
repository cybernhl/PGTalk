package org.springblade.im.mq.sender;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.entity.RechargeRecord;
import org.springblade.im.finance.vo.LineRechargeRecordVO;
import org.springblade.im.mq.producer.JsonMsgProducer;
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

	/**
	 * 发送注册消息
	 */
	public void sendRegisterMsg(ImUser user) {
		jsonMsgProducer.send(JSONObject.toJSONString(user), RabbitConstant.EXCHANGE_REGISTER);
	}

	/**
	 * 发送推荐消息
	 */
	public void sendRecommendMsg(ImUser user) {
		jsonMsgProducer.send(JSONObject.toJSONString(user), RabbitConstant.EXCHANGE_RECOMMEND);
	}

	public void sendPresentationMsg(LineRechargeRecordVO lineRechargeRecordVO){
		jsonMsgProducer.send(JSONObject.toJSONString(lineRechargeRecordVO), RabbitConstant.EXCHANGE_BUY_PRESENTATION);
	}

	/**
	 * 演唱會審核訂單監聽
	 *
	 */
	public void sendConcertPlaceOrderMsg(ConcertOrder concertOrder, Integer delayTime) {
		jsonMsgProducer.sendDelayMsg(Func.toJson(concertOrder), RabbitConstant.EXCHANGE_CANCEL_EXPIRED_CONCERT_ORDER, RabbitConstant.ROUTING_KEY_CANCEL_EXPIRED_CONCERT_ORDER, delayTime);
	}

	/**
	 * 发送充值消息
	 */
	public void sendRechargeMsg(ImUser user) {
		jsonMsgProducer.send(JSONObject.toJSONString(user), RabbitConstant.EXCHANGE_RECHARGE);
	}
}
