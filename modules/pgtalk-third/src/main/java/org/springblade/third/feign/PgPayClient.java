package org.springblade.third.feign;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.enums.PayModelEnums;
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.third.feign.IThirdPgPayClient;
import org.springblade.im.third.enums.TradeState;
import org.springblade.third.service.IThirdRechargeCodeRecordService;
import org.springblade.third.service.UserPayOrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * PG支付
 *
 * @author Tyd
 * @date 2021/10/26 14:16
 */
@ApiIgnore()
@RestController
public class PgPayClient implements IThirdPgPayClient {

	@Autowired
	private UserPayOrdersService userPayOrdersService;
	@Autowired
	private IThirdRechargeCodeRecordService thirdRechargeCodeRecordService;

	@Override
	public R<UserPayOrders> getPayOrderById(String orderNo) {
		UserPayOrders order = userPayOrdersService.getById(orderNo);
		if (Func.isEmpty(order)) {
			return R.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		return R.data(order);
	}

	@Override
	public R<UserPayOrders> getPayOrder(String mchId, String orderNo) {
		UserPayOrders order = userPayOrdersService.getPayOrderByOutTradeNo(orderNo, mchId);
		if (Func.isEmpty(order)) {
			return R.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		return R.data(order);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePayOrderStatus(String orderNo, Integer code, String msg) {
		boolean update = userPayOrdersService.update(Wrappers.<UserPayOrders>lambdaUpdate()
			.eq(UserPayOrders::getId, orderNo)
			.set(UserPayOrders::getPayType, PayModelEnums.信用卡.getValue())
			.set(UserPayOrders::getTradeState, TradeState.PAY_ERROR.name())
			.set(UserPayOrders::getTradeStateDesc, msg)
			.set(UserPayOrders::getUpdateTime, LocalDateTime.now())
		);
		if (update) {
			if (code == 501) {
				userPayOrdersService.processCallback(PayStatusCodeEnum.ORDER_PAY_TIME_OUT.getCode(), msg, orderNo);
			}
			if (code == 502) {
				userPayOrdersService.processCallback(PayStatusCodeEnum.ORDER_PAY_FAIL.getCode(), msg, orderNo);
			}
		}
	}

	@Override
	public R<Map<String,Object>> pgPaySuccess(UserPayOrders userPayOrders) {
		return R.data(userPayOrdersService.pgPaySuccess(userPayOrders));
	}

	@Override
	public R<BigDecimal> sumThirdRechargePgTotal(Long userId, String orderNo, Long startTime, Long endTime) {
		return R.data(thirdRechargeCodeRecordService.sumRechargePgTotal(userId, orderNo, startTime, endTime));
	}
}
