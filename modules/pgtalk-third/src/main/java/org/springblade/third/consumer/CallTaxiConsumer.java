package org.springblade.third.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.AbstractBizConsumer;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.entity.CallTaxiRecord;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.third.cache.TaxiCacheManager;
import org.springblade.third.model.enums.TraState;
import org.springblade.third.model.taxi.vo.TaxiVehiclesResultVO;
import org.springblade.third.sender.FanoutSender;
import org.springblade.third.service.CallTaxiApiService;
import org.springblade.third.service.CallTaxiService;
import org.springblade.third.service.ICallTaxiRecordService;
import org.springblade.third.utils.MessageFactory;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;

/**
 * 叫車服務消費者
 * @author Tyd
 * @date 2021/12/13 16:24
 */
@Slf4j
@Component
@RabbitListener(bindings = {@QueueBinding(
	value = @Queue(value = RabbitConstant.QUEUE_CALL_TAXI),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_CALL_TAXI,type = "x-delayed-message",arguments = {@Argument(name="x-delayed-type",value = "direct")}),
	key = {RabbitConstant.ROUTING_KEY_CALL_TAXI})},
	concurrency = "2"
)
public class CallTaxiConsumer extends AbstractBizConsumer<String> {

	@Autowired
	private FanoutSender fanoutSender;

	@Autowired
	private CallTaxiService callTaxiService;

	@Autowired
	private CallTaxiApiService callTaxiApiService;

	@Autowired
	private ICallTaxiRecordService callTaxiRecordService;

	@Autowired
	private TaxiCacheManager taxiCacheManager;

	@Autowired
	private MessageFactory messageFactory;

	@Autowired
	private ProducerManger producerManger;

	@Override
	@RedisLock(value = "UpdateCallTaxiStatusLock:", param = "#orderId")
	public boolean execute(String orderId) {
		CallTaxiRecord callTaxiOrder = callTaxiRecordService.getCallTaxiOrder(orderId);
		if (Func.isEmpty(callTaxiOrder)) {
			return true;
		}
		Long userId = callTaxiOrder.getUserId();
		if (TraState.isFinish(callTaxiOrder.getTraState())) {
			log.info("用戶:{}, 訂單號：{}, 訂單狀態：{} 無需再更新狀態, 退出隊列", userId, orderId, callTaxiOrder.getTraState());
			return true;
		}
		String accessToken = callTaxiService.getAccessToken(userId);
		if (Func.isBlank(accessToken)) {
			log.error("用戶:{}, 訂單號：{} 授權獲取失敗", userId, orderId);
			return false;
		}
		TaxiVehiclesResultVO taxiVehiclesResultVO = callTaxiApiService.dispatchQuery(userId, accessToken);
		if (Func.isEmpty(taxiVehiclesResultVO)) {
			log.error("用戶:{}, 訂單號：{} 查詢訂單狀態失敗,手動重回隊列", userId, orderId);
			fanoutSender.sendCallTaxiMsg(orderId, chooseDelayTime(2));
			return true;
		}
		if (!taxiVehiclesResultVO.isSuccess()) {
			log.error("用戶:{}, 訂單號：{} 查詢訂單狀態返回結果異常：{}", userId, orderId, taxiVehiclesResultVO.getMsg());
			return false;
		}
		List<TaxiVehiclesResultVO.Vehicles> orderList = taxiVehiclesResultVO.getVehicles();
		TaxiVehiclesResultVO.Vehicles vehicle = orderList.get(0);
		log.info("用戶:{}, 訂單號：{} 訂單訊息====={}", userId, orderId, Func.toJson(vehicle));
		int traState = vehicle.getTraState();
		if (traState != callTaxiOrder.getTraState()) {
			if (traState == 3) {
				callTaxiOrder.setDriverInfo(Func.toJson(vehicle.getDriverInfo()));
				callTaxiOrder.setCarNo(vehicle.getCarNo());
				long timestamp = Func.isEmpty(vehicle.getETATimeUTCT()) ? System.currentTimeMillis() : vehicle.getETATimeUTCT();
				LocalDateTime arriveTime = new Date(timestamp).toInstant().atOffset(ZoneOffset.ofHours(8)).toLocalDateTime();
				callTaxiOrder.setArriveTime(arriveTime);
			}
			callTaxiOrder.setTraState(traState);
			callTaxiOrder.setUpdateTime(LocalDateTime.now());
			callTaxiRecordService.updateById(callTaxiOrder);
			ImUser user = PGTalkUserCache.getImUser(userId);
			ImMessage message = messageFactory.callTaxiOrderStatusNotice(user, traState, orderId);
			producerManger.sendForwardMsg(message, userId);
		}
		if (!TraState.isFinish(traState)) {
			fanoutSender.sendCallTaxiMsg(orderId, chooseDelayTime(traState));
		}
		return true;
	}

	private int chooseDelayTime(int traState) {
		if (traState == 1) {
			return taxiCacheManager.getTaxiSearchCar();
		} else {
			return taxiCacheManager.getDefaultQueryTaxi();
		}
	}


	@Override
	public String getContext(String msg) {
		return msg;
	}

	@Override
	public String getConsumerType() {
		return "叫車服務";
	}

}
