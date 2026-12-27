package org.springblade.third.feign;

import lombok.AllArgsConstructor;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.im.third.entity.DeliveryOrder;
import org.springblade.im.third.entity.DeliveryTips;
import org.springblade.im.third.feign.IDeliveryClient;
import org.springblade.im.third.vo.DeliveryQuotationOrderVO;
import org.springblade.third.service.IDeliveryOrderService;
import org.springblade.third.service.IDeliveryTipsService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 外送服務
 *
 * @author Tyd
 * @date 2021/10/26 14:16
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class DeliveryClient implements IDeliveryClient {

	private IDeliveryOrderService deliveryOrderService;

	private IDeliveryTipsService deliveryTipsService;

	@Override
	public R<DeliveryOrder> getDeliveryOrderById(Long userId, Long orderId) {
		return R.data(deliveryOrderService.getDeliveryOrderById(userId, orderId));
	}

	@Override
	public R<DeliveryOrder> getDeliveryOrder(Long userId, String platformOrderNo) {
		return R.data(deliveryOrderService.getDeliveryOrder(userId, platformOrderNo));
	}

	@Override
	public R<DeliveryQuotationOrderVO> checkPriceChange(DeliveryOrder deliveryOrder) {
		Result<DeliveryQuotationOrderVO> result = deliveryOrderService.checkPriceChange(deliveryOrder);
		if (result.isSuccess()) {
			return R.data(result.getData());
		}
		return R.fail(result.getCode(), result.getMsg());
	}

	@Override
	public R<DeliveryOrder> deliveryCreditCardPaySuccess(Long userId, String platformOrderNo, String extendData) {
		return deliveryOrderService.deliveryCreditCardPaySuccess(userId, platformOrderNo, extendData);
	}

	@Override
	public R<DeliveryTips> getDeliveryTipsOrder(String orderId) {
		return R.data(deliveryTipsService.getById(orderId));
	}

	@Override
	public R<DeliveryTips> deliveryTipsCreditCardPaySuccess(Long userId, String orderId) {
		return deliveryOrderService.deliveryTipCreditCardPaySuccess(userId, orderId);
	}

	@Override
	public R saveDeliveryTipsOrder(DeliveryTips deliveryTips) {
		return R.status(deliveryTipsService.save(deliveryTips));
	}

}
