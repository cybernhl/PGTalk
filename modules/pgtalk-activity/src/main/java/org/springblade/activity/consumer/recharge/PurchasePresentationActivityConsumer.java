package org.springblade.activity.consumer.recharge;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.consumer.AbstractActivityConsumer;
import org.springblade.activity.enums.ActivityEnums;
import org.springblade.activity.enums.ConsumerEnums;
import org.springblade.activity.service.PgpPurchasePresentationService;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.activity.enums.RechargeMode;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 滿贈活動
 * @author Tyd
 */
@Component
@Slf4j
@RabbitListener(bindings = @QueueBinding(
	value = @Queue(value = RabbitConstant.QUEUE_BUY_PRESENTATION, durable = "true"),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_BUY_PRESENTATION, type = ExchangeTypes.FANOUT)))
public class PurchasePresentationActivityConsumer extends AbstractActivityConsumer<LineRechargeRecord> {

	@Autowired
	private PgpPurchasePresentationService pgpPurchasePresentationService;

	@Override
	public boolean execute(LineRechargeRecord lineRechargeRecord) {
		pgpPurchasePresentationService.fullPresentationActivity(lineRechargeRecord.getUserId(),lineRechargeRecord.getId().toString(),lineRechargeRecord.getRealMoney(), RechargeMode.ONLINE.getCode());
		return true;
	}

	@Override
	public LineRechargeRecord getContext(String msg) {
		return JSONObject.parseObject(msg, LineRechargeRecord.class);
	}

	@Override
	public String getConsumerType() {
		return ConsumerEnums.充值消息.name();
	}

	@Override
	public String getActivityType() {
		return ActivityEnums.滿額購點贈送.name();
	}
}
