package org.springblade.third.controller;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.support.Kv;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.dto.PayAnalyzeDataDTO;
import org.springblade.im.finance.dto.PayOrderDTO;
import org.springblade.im.third.cache.ThirdManagerCache;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.im.third.enums.TradeState;
import org.springblade.third.model.dto.PgPayOrderDTO;
import org.springblade.third.model.dto.PgPayRefundDTO;
import org.springblade.third.model.dto.PgRechargeOrderDTO;
import org.springblade.third.model.enums.AppType;
import org.springblade.third.model.vo.PaymentCodeInfo;
import org.springblade.third.model.vo.RechargeOrderVO;
import org.springblade.third.service.MicroPayService;
import org.springblade.third.service.RechargePayService;
import org.springblade.third.service.UserPayOrdersService;
import org.springblade.third.service.UserPayRefundOrdersService;
import org.springblade.third.utils.ApiUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.util.Objects;

/**
 * Pg支付订单
 *
 * @author Tyd
 * @date 2021/06/29 16:08
 */
@Api(tags = "PG支付订单")
@Controller
@RequestMapping("/payOrder")

public class PGTalkPayController {

	@Autowired
	private UserPayOrdersService userPayOrdersService;

	@Autowired
	private MicroPayService microPayService;

	@Autowired
	private RechargePayService rechargePayService;

	@Autowired
	private Environment environment;

	@Autowired
	private UserPayRefundOrdersService userPayRefundOrdersService;

	@Login
	@ApiOperation("解析订单")
	@PostMapping("/analyzeData")
	@ResponseBody
	public Result analyzeData(@RequestBody PayAnalyzeDataDTO dto) {
		return userPayOrdersService.analyzeData(dto);
	}

	@Login
	@ApiOperation("支付订单")
	@PostMapping("/pay")
	@ResponseBody
	@RedisLock(value = "PayOrder:", param = "#dto.outTradeNo")
	public Result payOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody PayOrderDTO dto) {
		dto.setUserId(loginUserId);
		return userPayOrdersService.payOrder(dto);
	}

	@ApiOperation("檢查订单狀態")
	@GetMapping("/checkPayStatus")
	@ResponseBody
	public Result checkPayStatus(@RequestParam String appId, @RequestParam String data) {
		MerchantManager merchantManager = ThirdManagerCache.getMerchantManager(appId);
		if (Objects.isNull(merchantManager)) {
			return Result.createFail(TipConstant.BUSINESS_NOT_EXISTS);
		}
		String dataKey = merchantManager.getDataKey();
		try {
			data = data.replace(" ", "+");
			// 處理base64轉義字符
			if (!StringUtils.contains(data, "+")) {
				data = URLDecoder.decode(data, "UTF-8");
			}
		} catch (UnsupportedEncodingException e) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		String decodeData = ApiUtils.decodeData(dataKey, data, merchantManager.getAesNew() == 1);
		UserPayOrders userPayOrders = userPayOrdersService.getById(decodeData);
		if (Objects.isNull(userPayOrders)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (!TradeState.NOT_PAY.name().equals(userPayOrders.getTradeState())) {
			return Result.data(Kv.create()
				.set("tradeState", userPayOrders.getTradeState())
				.set("redirectUrl", userPayOrders.getRedirectUrl())
			);
		}
		return Result.data(Kv.create().set("tradeState", userPayOrders.getTradeState()));
	}

	@ApiOperation("生成付款碼")
	@PostMapping("/generatePaymentCode")
	@ResponseBody
	@RedisLock(value = "GeneratePaymentCodeLock:", param = "#loginUserId")
	public Result<PaymentCodeInfo> generatePaymentCode(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.data(microPayService.generatePaymentCode(loginUserId));
	}

	@ApiOperation("模擬付款碼下單")
	@GetMapping("/placeOrder")
	@ResponseBody
	public ApiResult placeOrder(@RequestParam(defaultValue="1") String paymentCode, @RequestParam(defaultValue="10") BigDecimal amount, @RequestParam(required = false) BigDecimal useDiscountMoney,@RequestParam(defaultValue="MRATRETANXWZQKIZ9X") String mchId, @RequestParam(defaultValue="測試付款碼下單") String description) {
		String prod = "prod";
		String profile = environment.getActiveProfiles()[0];
		if(prod.equals(profile)){
			return ApiResult.fail(TipConstant.ERROR);
		}
		PgPayOrderDTO pgPayOrderDTO = new PgPayOrderDTO();
		pgPayOrderDTO.setMchId(mchId);
		pgPayOrderDTO.setDescription(description);
		pgPayOrderDTO.setOutTradeNo(IdWorker.get32UUID());
		pgPayOrderDTO.setTradeType(AppType.MICROPAY.getValue());
		pgPayOrderDTO.setExpireTime(DateUtils.formatDateTime(DateUtils.plusMinutes(DateUtils.now(), 10)));
		pgPayOrderDTO.setAttach("");
		pgPayOrderDTO.setNotifyUrl("");
		pgPayOrderDTO.setRedirectUrl("");
		pgPayOrderDTO.setAmount(amount);
		pgPayOrderDTO.setPayFee(BigDecimal.ZERO);
		pgPayOrderDTO.setTotal(amount);
		pgPayOrderDTO.setUseDiscountMoney(useDiscountMoney);
		pgPayOrderDTO.setPaymentCode(paymentCode);
		return userPayOrdersService.buildOrder(pgPayOrderDTO);
	}

	@ApiOperation("生成儲值碼")
	@PostMapping("/generateRechargeCode")
	@ResponseBody
	@RedisLock(value = "GenerateRechargeCodeLock:", param = "#loginUserId")
	public Result<PaymentCodeInfo> generateRechargeCode(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(required = false) BigDecimal amount) {
		return rechargePayService.generateRechargeCode(loginUserId, amount);
	}

	@ApiOperation("模擬儲值碼下單")
	@GetMapping("/rechargePlaceOrder")
	@ResponseBody
	public ApiResult<RechargeOrderVO> rechargePlaceOrder(@RequestParam(defaultValue="1") String rechargeCode, @RequestParam(defaultValue="1") String orderNo, @RequestParam(defaultValue="10") BigDecimal amount, @RequestParam(defaultValue="MRATRETANXWZQKIZ9X") String mchId, @RequestParam(defaultValue="0") Integer status) {
		String prod = "prod";
		String profile = environment.getActiveProfiles()[0];
		if(prod.equals(profile)){
			return ApiResult.fail(TipConstant.ERROR);
		}
		PgRechargeOrderDTO pgRechargeOrderDTO = new PgRechargeOrderDTO();
		pgRechargeOrderDTO.setMchId(mchId);
		pgRechargeOrderDTO.setOutTradeNo(orderNo);
		pgRechargeOrderDTO.setAttach("");
		pgRechargeOrderDTO.setRechargeCode(rechargeCode);
		if (status == 1) {
			return rechargePayService.confirmRecharge(pgRechargeOrderDTO);
		} else if (status == 2) {
			return rechargePayService.cancelRecharge(pgRechargeOrderDTO);
		} else {
			return rechargePayService.generateRechargeOrder(pgRechargeOrderDTO);
		}
	}

	@ApiOperation("模擬退款")
	@GetMapping("/refund")
	@ResponseBody
	public ApiResult refund(@RequestParam(defaultValue="1") String orderNo, @RequestParam(defaultValue="MRATRETANXWZQKIZ9X") String mchId) {
		String prod = "prod";
		String profile = environment.getActiveProfiles()[0];
		if(prod.equals(profile)){
			return ApiResult.fail(TipConstant.ERROR);
		}
		PgPayRefundDTO refundDTO = new PgPayRefundDTO();
		refundDTO.setMchId(mchId);
		refundDTO.setOutTradeNo(orderNo);
		refundDTO.setOutRefundNo(IdWorker.get32UUID());
		refundDTO.setRefundDesc("模擬退款");
		return userPayRefundOrdersService.refund(refundDTO);
	}
}
