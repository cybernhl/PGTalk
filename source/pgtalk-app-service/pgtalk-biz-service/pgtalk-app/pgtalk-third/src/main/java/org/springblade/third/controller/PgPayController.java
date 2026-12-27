package org.springblade.third.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.utils.ApiResult;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.cache.ThirdManagerCache;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.third.common.sign.annotation.ThirdSign;
import org.springblade.third.model.dto.*;
import org.springblade.third.model.enums.AuthType;
import org.springblade.third.service.GameRechargeRecordService;
import org.springblade.third.service.ThirdTransactionRecordService;
import org.springblade.third.service.UserPayOrdersService;
import org.springblade.third.service.UserPayRefundOrdersService;
import org.springblade.third.utils.ApiUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Objects;

/**
 * PG支付控制器
 *
 * @author Tyd
 * @date 2020/08/21 10:24
 */
@Api(tags = "Pg支付")
@Controller
@RequestMapping("/pgPay")

public class PgPayController {

    @Autowired
    private UserPayOrdersService userPayOrdersService;

    @Autowired
    private UserPayRefundOrdersService userPayRefundOrdersService;

    @Autowired
    private GameRechargeRecordService gameRechargeRecordService;

    @Autowired
    private ThirdTransactionRecordService thirdTransactionRecordService;

    @ThirdSign(type = AuthType.MERCHANT)
    @ApiOperation("预下单")
    @PostMapping("/transaction/order")
    @ResponseBody
	public ApiResult order(@RequestBody CommonRequestDTO dto) {
        PgPayOrderDTO pgPayOrderDTO = JSONObject.parseObject(dto.getInput_Data(), PgPayOrderDTO.class);
        return userPayOrdersService.buildOrder(pgPayOrderDTO);
    }

    @ThirdSign(type = AuthType.MERCHANT)
    @ApiOperation("退款")
    @PostMapping("/transaction/refund")
    @ResponseBody
	public ApiResult refund(@RequestBody CommonRequestDTO dto) {
        PgPayRefundDTO payRefundDTO = JSONObject.parseObject(dto.getInput_Data(), PgPayRefundDTO.class);
        return userPayRefundOrdersService.refund(payRefundDTO);
    }

    @ThirdSign(type = AuthType.MERCHANT)
    @ApiOperation("查询退款")
    @PostMapping("/transaction/refundQuery")
    @ResponseBody
    public ApiResult refundQuery(@RequestBody CommonRequestDTO dto) {
        PgPayQueryRefundDTO queryRefundDTO = JSONObject.parseObject(dto.getInput_Data(), PgPayQueryRefundDTO.class);
        return userPayRefundOrdersService.queryRefund(queryRefundDTO);
    }

    @ThirdSign(type = AuthType.MERCHANT)
    @ApiOperation("查询订单")
    @PostMapping("/transaction/orderQuery")
    @ResponseBody
    public ApiResult orderQuery(@RequestBody CommonRequestDTO dto) {
        PgPayQueryOrderDTO queryOrderDTO = JSONObject.parseObject(dto.getInput_Data(), PgPayQueryOrderDTO.class);
        return userPayOrdersService.queryOrder(queryOrderDTO);
    }

    @ThirdSign(type = AuthType.MERCHANT)
    @ApiOperation("关闭订单")
    @PostMapping("/transaction/closeOrder")
    @ResponseBody
    public ApiResult closeOrder(@RequestBody CommonRequestDTO dto) {
        PgPayQueryOrderDTO queryOrderDTO = JSONObject.parseObject(dto.getInput_Data(), PgPayQueryOrderDTO.class);
        return userPayOrdersService.closeOrder(queryOrderDTO);
    }

    @ApiOperation("支付页面")
    @GetMapping("/page")
    public String page(@RequestParam(name = "app_id") String appId, @RequestParam(name = "prepay_id") String prepayId, ModelMap model) {
		MerchantManager merchantManager = ThirdManagerCache.getMerchantManager(appId);
		if (Func.isEmpty(merchantManager)) {
			model.put("msg", "商戶號不存在");
			return "payError";
		}
		String dataKey = merchantManager.getDataKey();
		if (Func.isBlank(prepayId)) {
			model.put("msg", "訂單號不存在[1]");
			return "payError";
		}
		try {
			prepayId = prepayId.replace(" ", "+");
			// 處理base64轉義字符
			if (!StringUtils.contains(prepayId, "+")) {
				prepayId = URLDecoder.decode(prepayId, "UTF-8");
			}
		} catch (UnsupportedEncodingException e) {
			model.put("msg", "訂單號不存在[2]");
			return "payError";
		}
		String decodeData = ApiUtils.decodeData(dataKey, prepayId, merchantManager.getAesNew() == 1);
		UserPayOrders userPayOrders = userPayOrdersService.getById(decodeData);
		if (Objects.isNull(userPayOrders)) {
			model.put("msg", "訂單號不存在[3]");
			return "payError";
		}
        return "payPage";
    }

    @ApiOperation("支付错误页面")
    @GetMapping("/error")
    public String error(@RequestParam String msg, ModelMap model) {
        model.put("msg", msg);
        return "payError";
    }

    @ThirdSign(aesNew = true, type = AuthType.MERCHANT)
    @ApiOperation("游戏充值")
    @PostMapping("/gameRecharge")
    @ResponseBody
	public ApiResult recharge(@RequestBody CommonRequestDTO dto) {
        ThirdGameRechargeDTO gameRechargeDTO = JSONObject.parseObject(dto.getInput_Data(), ThirdGameRechargeDTO.class);
        return gameRechargeRecordService.gameRecharge(gameRechargeDTO);
    }

    @ThirdSign(aesNew = true, type = AuthType.MERCHANT)
    @ApiOperation("第三方交易")
    @PostMapping("/thirdTradeApi")
    @ResponseBody
	public ApiResult thirdTradeApi(@RequestBody CommonRequestDTO dto) {
        ThirdTransactionDTO thirdTransactionDTO = JSONObject.parseObject(dto.getInput_Data(), ThirdTransactionDTO.class);
        return thirdTransactionRecordService.thirdTransaction(thirdTransactionDTO);
    }
}
