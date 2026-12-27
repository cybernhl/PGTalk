package org.springblade.activity.consumer.recharge;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.consumer.AbstractActivityConsumer;
import org.springblade.activity.enums.ActivityEnums;
import org.springblade.activity.enums.ConsumerEnums;
import org.springblade.activity.service.PgpPurchasePresentationService;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.activity.dto.LineRechargeVO;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 滿贈活動
 *
 * @author Tyd
 */
@Component
@Slf4j
@RabbitListener(bindings = @QueueBinding(
	value = @Queue(value = RabbitConstant.QUEUE_LINE_BUY_PRESENTATION, durable = "true"),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_LINE_BUY_PRESENTATION, type = ExchangeTypes.FANOUT)))
public class LinePurchasePresentationActivityConsumer extends AbstractActivityConsumer<LineRechargeVO> {

	@Autowired
	private PgpPurchasePresentationService pgpPurchasePresentationService;

	@Override
	public boolean execute(LineRechargeVO lineRechargeRecord) {
		pgpPurchasePresentationService.fullPresentationActivity(lineRechargeRecord.getUserId(), lineRechargeRecord.getOrderNo(), lineRechargeRecord.getAmount(), lineRechargeRecord.getRechargeMode());
		return true;
	}

	@Override
	public LineRechargeVO getContext(String msg) {
		return JSONObject.parseObject(msg, LineRechargeVO.class);
	}

	@Override
	public String getConsumerType() {
		return ConsumerEnums.充值消息.name();
	}

	@Override
	public String getActivityType() {
		return ActivityEnums.線下儲值滿額購點贈送.name();
	}
}
