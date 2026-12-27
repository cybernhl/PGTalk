package org.springblade.activity.consumer.concert;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.service.IConcertOrderService;
import org.springblade.common.mq.AbstractBizConsumer;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.ConcertOrder;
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
	value = @Queue(value = RabbitConstant.QUEUE_CANCEL_EXPIRED_CONCERT_ORDER),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_CANCEL_EXPIRED_CONCERT_ORDER,type = "x-delayed-message",arguments = {@Argument(name="x-delayed-type",value = "direct")}),
	key = {RabbitConstant.ROUTING_KEY_CANCEL_EXPIRED_CONCERT_ORDER})},
	concurrency = "2"
)
public class ConcertExpiredOrderConsumer extends AbstractBizConsumer<ConcertOrder> {

	@Autowired
	private IConcertOrderService concertOrderService;

	@Override
	public boolean execute(ConcertOrder concertOrder) {
		log.debug("開始處理過期演唱會訂單,用戶：{}, 訂單號：{}", concertOrder.getUserId(), concertOrder.getId());
		Result result = concertOrderService.cancelOrder(concertOrder.getUserId(), concertOrder.getId());
		log.info("用戶：{}, 訂單號：{}, 過期演唱會訂單处理结果==={}", concertOrder.getUserId(), concertOrder.getId(), result.getMsg());
		return true;
	}

	@Override
	public ConcertOrder getContext(String msg) {
		return JSONObject.parseObject(msg, ConcertOrder.class);
	}

	@Override
	public String getConsumerType() {
		return "取消演唱會門票過期訂單";
	}

}
