package org.springblade.creditcard.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.enums.OrderType;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.creditcard.config.CreditCardConfig;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.factory.CreditCardFactory;
import org.springblade.creditcard.factory.CreditCardPayFactory;
import org.springblade.creditcard.model.CreditCardCallbackVO;
import org.springblade.creditcard.model.CreditCardPayDTO;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.user.dto.UserCreditCardDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/02/20 16:58
 */
@Api(tags = "信用卡")
@Slf4j
@Controller
@RequestMapping("/creditCard")
public class CreditCardController {

	@Autowired
	private CreditCardConfig creditCardConfig;

	@Autowired
	private CreditCardPayFactory creditCardPayFactory;

	@Autowired
	private CreditCardFactory creditCardFactory;

	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;

    @ApiOperation(value = "信用卡支付")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "orderType", value = "订单类型  QRCode 扫码支付 Taxi 大车队 BuyPGP 购买PGP Diamond 购买钻石 Delivery 外送服務 " +
			"DeliveryTips 外送服務小費 Movie 影片 Blessing 祈福 PgPay PG支付 Concert 演唱會 Bind 綁定信用卡", paramType = "path", dataType = "string"),
	})
	@PostMapping("/{orderType}/creditCardPay")
    @ResponseBody
    public Result creditCardPay(@ApiIgnore @LoginUser Long loginUserId, @PathVariable String orderType,@RequestBody CreditCardPayDTO creditCardPayDTO) {
        return creditCardPayFactory.getCreditCardPayService(orderType).creditCardPay(loginUserId, creditCardPayDTO);
    }

	@ApiOperation(value = "Web信用卡支付")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "orderType", value = "订单类型  QRCode 扫码支付 Taxi 大车队 BuyPGP 购买PGP Diamond 购买钻石 Delivery 外送服務 " +
			"DeliveryTips 外送服務小費 Movie 影片 Blessing 祈福 PgPay PG支付 Concert 演唱會 Bind 綁定信用卡", paramType = "path", dataType = "string"),
	})
	@GetMapping("/{orderType}/webCreditCardPay")
	public ModelAndView webCreditCardPay(@ApiIgnore @LoginUser Long loginUserId,@PathVariable String orderType, CreditCardPayDTO creditCardPayDTO) {
		// 轉換前端給的信用卡信息
		if (Func.isNotBlank(creditCardPayDTO.getCreditCard())) {
			creditCardPayDTO.setUserCreditCard(JSON.parseObject(creditCardPayDTO.getCreditCard(), UserCreditCardDTO.class));
		}
		Result result = creditCardPayFactory.getCreditCardPayService(orderType).creditCardPay(loginUserId, creditCardPayDTO);
		if (!result.isSuccess()) {
			return redirectWebPage(creditCardConfig.getType(), orderType, "1", "", result.getCode());
		}
		JSONObject jsonObject = JSON.parseObject(Func.toJson(result.getData()));
		int jumpType = jsonObject.getIntValue("jumpType");
		String content = jsonObject.getString("content");
		if (jumpType == 2) {
			return new ModelAndView(new RedirectView(content));
		} else {
			return new ModelAndView("creditCardPage", Kv.create().set("content", content));
		}
	}

	@ApiOperation(value = "信用卡支付回调")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "type", value = "信用卡类型 sinopac 永丰 ctbc 中国信托", paramType = "path", dataType = "string"),
		@ApiImplicitParam(name = "orderType", value = "订单类型  QRCode 扫码支付 Taxi 大车队 BuyPGP 购买PGP Diamond 购买钻石 Delivery 外送服務 " +
			"DeliveryTips 外送服務小費 Movie 影片 Blessing 祈福 PgPay PG支付 Concert 演唱會 Bind 綁定信用卡", paramType = "path", dataType = "string"),
	})
	@RequestMapping(value = "/callback/{type}/{orderType}", method = {RequestMethod.GET, RequestMethod.POST})
	public ModelAndView callback(@PathVariable String type, @PathVariable String orderType, @RequestParam Map<String, String> params, ModelMap model) {
		log.info("{}信用卡{}支付回调===={}", type, orderType, Func.toJson(params));
		Result<CreditCardCallbackVO> creditCardCallback = creditCardFactory.getCreditCardService(type).callback(params);
		Result callback = creditCardPayFactory.getCreditCardPayService(orderType).callback(type, creditCardCallback);
		boolean success = callback.isSuccess() && Func.isNotEmpty(callback.getData());
		int status = callback.getCode();
		if (success) {
			status = 1;
			model.put("status", status);
			model.put("order", callback.getData());
		} else {
			model.put("status", status);
			model.put("order", Kv.create());
		}
		model.put("creditCardOrderNo", creditCardCallback.getData().getOrderNo());
		model.put("type", type);
		model.put("orderType", orderType);
		model.put("appType", params.getOrDefault("appType", "0"));
		model.put("msg", callback.getMsg());
		log.info("{}信用卡{}支付處理回調結果====={}", type, orderType, Func.toJson(callback));
		OrderType enums = OrderType.valueOf(orderType);
		String orderNo = creditCardCallback.getData().getOrderNo();
		String appType = params.getOrDefault("appType", "0");
		boolean isWeb = "1".equals(appType);
		return backToPage(type, orderType, model, enums, orderNo, appType, isWeb, status);
	}

	/**
	 * 返回頁面
	 * @param type
	 * @param orderType
	 * @param model
	 * @param enums
	 * @param orderNo
	 * @param appType
	 * @param isWeb
	 * @return
	 */
	private ModelAndView backToPage(String type, String orderType, ModelMap model, OrderType enums, String orderNo, String appType, boolean isWeb, Integer status) {
		switch (enums) {
			case QRCode:
				return new ModelAndView("creditCardQrCodePayPage", model);
			case Taxi:
				return new ModelAndView("creditCardTaxiPayPage", model);
			case Delivery:
			case DeliveryTips:
				return new ModelAndView("creditCardDeliveryPayPage", model);
			case Movie:
				return new ModelAndView("creditCardMoviePayPage", model);
			case Blessing:
				return new ModelAndView("creditCardBlessingPayPage", model);
			case PgPay:
				return new ModelAndView("creditCardPgPayPage", model);
			case Concert:
				return new ModelAndView("creditCardConcertPayPage", model);
			case Bind:
				if (!isWeb) {
					return new ModelAndView("creditCardBindPayPage", model);
				}
			case BuyPGP:
				if (!isWeb) {
					return new ModelAndView("creditCardBugPGPPayPage", model);
				}
			case Diamond:
				if (!isWeb) {
					return new ModelAndView("creditCardDiamondPayPage", model);
				}
			default:
				return redirectWebPage(type, orderType, appType, orderNo, status);
		}
	}

	/**
	 * 重定向地址
	 * @param type
	 * @param orderType
	 * @param appType
	 * @return
	 */
	public ModelAndView redirectWebPage(String type, String orderType, String appType, String orderNo, Integer status) {
		StringBuilder redirectUrl = new StringBuilder(creditCardConfig.getWebCallbackUrl().concat(StringPool.QUESTION_MARK));
		redirectUrl.append("appType=" + appType);
		redirectUrl.append(StringPool.AMPERSAND);
		redirectUrl.append("creditCardType=" + type);
		redirectUrl.append(StringPool.AMPERSAND);
		redirectUrl.append("orderType=" + orderType);
		redirectUrl.append(StringPool.AMPERSAND);
		redirectUrl.append("orderId=" + orderNo);
		redirectUrl.append(StringPool.AMPERSAND);
		redirectUrl.append("status=" + status);
		return new ModelAndView(new RedirectView(redirectUrl.toString()));
	}

	@ApiOperation(value = "信用卡訂單查詢")
	@GetMapping("/queryOrder/{orderType}/{orderNo}")
	@RedisLock(value = "CreditCardCallbackLock:", param = "#orderNo")
	public ModelAndView queryOrder(@PathVariable String orderType, @PathVariable String orderNo, @RequestParam(defaultValue = "sinopac") String type, @RequestParam(defaultValue = "0") String appType, ModelMap model) {
		OrderType enums = OrderType.valueOf(orderType);
		boolean isWeb = "1".equals(appType);
		model.put("creditCardOrderNo", orderNo);
		model.put("type", type);
		model.put("orderType", orderType);
		model.put("appType", appType);
		CreditCardConsumerRecord creditCardConsumerRecord = creditCardConsumerRecordService.getCreditCardConsumerRecord(orderNo, type, null);
		if (Func.isEmpty(creditCardConsumerRecord)) {
			log.error("{}信用卡{}查詢訂單號：{},訂單不存在", type, orderType, orderNo);
			model.put("status", 500);
			model.put("order", Kv.create());
			model.put("msg", "訂單不存在");
			return backToPage(type, orderType, model, enums, orderNo, appType, isWeb, -1);
		}
		log.info("{}信用卡{}查詢訂單號：{}===={}", type, orderType, orderNo, Func.toJson(creditCardConsumerRecord));
		if (PayStatus.ERROR.getCode() == creditCardConsumerRecord.getPayStatus() || PayStatus.CANCEL.getCode() == creditCardConsumerRecord.getPayStatus()) {
			model.put("status", PayStatus.CANCEL.getCode() == creditCardConsumerRecord.getPayStatus() ? 501 : 502);
			model.put("order", Kv.create());
			model.put("msg", creditCardConsumerRecord.getPayStatusDesc());
			log.error("{}信用卡{}支付訂單查詢結果====={}", type, orderType, creditCardConsumerRecord.getPayStatusDesc());
			return backToPage(type, orderType, model, enums, orderNo, appType, isWeb, creditCardConsumerRecord.getPayStatus());
		}
		Result callback;
		if (PayStatus.NO_PAY.getCode() == creditCardConsumerRecord.getPayStatus()) {
			Result<CreditCardCallbackVO> creditCardCallback = creditCardFactory.getCreditCardService(creditCardConsumerRecord.getCreditCardType()).activeRequestStatus(creditCardConsumerRecord.getOrderNo());
			callback = creditCardPayFactory.getCreditCardPayService(orderType).callback(type, creditCardCallback);
		} else {
			callback = creditCardPayFactory.getCreditCardPayService(orderType).queryOrder(creditCardConsumerRecord);
		}
		boolean success = callback.isSuccess() && Func.isNotEmpty(callback.getData());
		int status = callback.getCode();
		if (success) {
			status = 1;
			model.put("status", status);
			model.put("order", callback.getData());
		} else {
			model.put("status", callback.getCode());
			model.put("order", Kv.create());
			model.put("msg", callback.getMsg());
		}
		model.put("msg", callback.getMsg());
		log.info("{}信用卡{}支付訂單查詢結果====={}", type, orderType, Func.toJson(callback));
		return backToPage(type, orderType, model, enums, orderNo, appType, isWeb, status);
	}

	@ApiOperation(value = "信用卡訂單狀態查詢")
	@GetMapping("/queryOrderStatus")
	@ResponseBody
	public Result queryOrderStatus(@RequestParam String creditCardType, @RequestParam String orderNo) {
		CreditCardConsumerRecord creditCardConsumerRecord = creditCardConsumerRecordService.getCreditCardConsumerRecord(orderNo, creditCardType, null);
		if (Func.isEmpty(creditCardConsumerRecord)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		return Result.data(Kv.create()
			.set("payStatus", creditCardConsumerRecord.getPayStatus())
			.set("payStatusDesc", creditCardConsumerRecord.getPayStatusDesc()));
	}
}
