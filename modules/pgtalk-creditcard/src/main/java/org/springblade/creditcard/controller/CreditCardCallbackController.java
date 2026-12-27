package org.springblade.creditcard.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.common.enums.OrderType;
import org.springblade.creditcard.factory.CreditCardFactory;
import org.springblade.creditcard.factory.CreditCardPayFactory;
import org.springblade.creditcard.model.CreditCardCallbackVO;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.third.enums.PayStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/02/20 16:58
 */
@Slf4j
@Api(tags = "信用卡支付回调")
@Controller
@RequestMapping("/creditCardCallback")
public class CreditCardCallbackController {

	@Autowired
	private CreditCardPayFactory creditCardPayFactory;

	@Autowired
	private CreditCardFactory creditCardFactory;

	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;

	@ApiOperation(value = "信用卡支付回调", notes = "sinopac 永丰 ctbc 中国信托")
    @RequestMapping(value = "/{type}/callback", method = {RequestMethod.POST, RequestMethod.GET})
	@ResponseBody
    public Result callback(@PathVariable String type, @RequestParam Map<String, String> params) {
		log.info("{}信用卡支付服務端回调===={}", type, Func.toJson(params));
		if (params.isEmpty()) {
			return Result.success(TipConstant.SUCCESS);
		}
		Result<CreditCardCallbackVO> callback = creditCardFactory.getCreditCardService(type).callback(params);
		CreditCardCallbackVO creditCardCallbackVO = callback.getData();
		String orderNo = creditCardCallbackVO.getOrderNo();
		CreditCardConsumerRecord creditCardConsumerRecord = creditCardConsumerRecordService.getCreditCardConsumerRecord(orderNo, type, PayStatus.NO_PAY.getCode());
		if (Func.isEmpty(creditCardConsumerRecord)) {
			return Result.createFail("訂單不存在");
		}
		OrderType orderType = OrderType.acquireByCode(creditCardConsumerRecord.getOrderType());
		if (Func.isEmpty(orderType)) {
			return Result.fail("不支持的訂單類型");
		}
		Result result = creditCardPayFactory.getCreditCardPayService(orderType.name()).callback(type, callback);
		return Result.status(result.isSuccess());
	}
}
