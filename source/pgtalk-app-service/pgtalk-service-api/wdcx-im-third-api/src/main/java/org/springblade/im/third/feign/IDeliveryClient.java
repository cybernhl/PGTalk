package org.springblade.im.third.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.third.entity.DeliveryOrder;
import org.springblade.im.third.entity.DeliveryTips;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_THIRD_NAME
)
public interface IDeliveryClient {

	String API_PREFIX = "/client";
	String GET_DELIVERY_ORDER_BY_ID = API_PREFIX + "/get-delivery-order-by-id";
	String CHECK_PRICE_CHANGE = API_PREFIX + "/check-price-change";
	String DELIVERY_CREDIT_CARD_PAY_SUCCESS = API_PREFIX + "/delivery-credit-card-pay-success";
	String GET_DELIVERY_TIPS_ORDER = API_PREFIX + "/get-delivery-tips-order";
	String DELIVERY_TIPS_CREDIT_CARD_PAY_SUCCESS = API_PREFIX + "/delivery-tips-credit-card-pay-success";
	String SAVE_DELIVERY_TIPS_ORDER = API_PREFIX + "/save-delivery-tips-order";
	String GET_DELIVERY_ORDER = API_PREFIX + "/get-delivery-order";

	@PostMapping(GET_DELIVERY_ORDER_BY_ID)
	R<DeliveryOrder> getDeliveryOrderById(@RequestParam Long userId, @RequestParam Long orderId);

	@PostMapping(GET_DELIVERY_ORDER)
	R<DeliveryOrder> getDeliveryOrder(@RequestParam Long userId, @RequestParam String platformOrderNo);

	@PostMapping(CHECK_PRICE_CHANGE)
	R checkPriceChange(@RequestBody DeliveryOrder deliveryOrder);

	@PostMapping(DELIVERY_CREDIT_CARD_PAY_SUCCESS)
	R<DeliveryOrder> deliveryCreditCardPaySuccess(@RequestParam Long userId, @RequestParam String platformOrderNo, @RequestParam String extendData);

	@PostMapping(GET_DELIVERY_TIPS_ORDER)
	R<DeliveryTips> getDeliveryTipsOrder(@RequestParam String orderId);

	@PostMapping(DELIVERY_TIPS_CREDIT_CARD_PAY_SUCCESS)
	R<DeliveryTips> deliveryTipsCreditCardPaySuccess(@RequestParam Long userId, @RequestParam String orderId);

	@PostMapping(SAVE_DELIVERY_TIPS_ORDER)
	R saveDeliveryTipsOrder(@RequestBody DeliveryTips deliveryTips);
}
