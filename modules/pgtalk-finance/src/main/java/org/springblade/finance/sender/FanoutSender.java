package org.springblade.finance.sender;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.JsonMsgProducer;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.finance.entity.ConsumerPresentationRecordActivity;
import org.springblade.im.finance.entity.ConsumerTransferRecord;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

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

	public void sendPresentationMsg(LineRechargeRecord record){
		jsonMsgProducer.send(JSONObject.toJSONString(record), RabbitConstant.EXCHANGE_BUY_PRESENTATION);
	}

	public void sendConsumerMsg(ConsumerPresentationRecordActivity activity){
		jsonMsgProducer.send(JSONObject.toJSONString(activity), RabbitConstant.EXCHANGE_CONSUMER_PRESENTATION);
	}
}
