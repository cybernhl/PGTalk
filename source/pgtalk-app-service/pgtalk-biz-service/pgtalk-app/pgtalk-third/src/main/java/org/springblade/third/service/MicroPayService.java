package org.springblade.third.service;

import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.common.utils.ApiResult;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.third.model.vo.PaymentCodeInfo;

public interface MicroPayService {

	ApiResult microPay(UserPayOrders payOrders, MerchantManager merchantManager);

	PaymentCodeInfo generatePaymentCode(Long userId);
}
