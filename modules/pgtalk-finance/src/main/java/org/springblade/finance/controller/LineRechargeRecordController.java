package org.springblade.finance.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.dto.LinePaymentDTO;
import org.springblade.finance.model.dto.LineRechargeBillDTO;
import org.springblade.finance.model.dto.LineRechargeDTO;
import org.springblade.finance.model.vo.ImLineRechargeRecordVo;
import org.springblade.finance.service.LineRechargeRecordService;
import org.springblade.finance.service.TransferBankService;
import org.springblade.finance.virtualaccount.factory.BankAccountMethodConfiguration;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.enums.BankAccountType;
import org.springblade.im.finance.vo.TransferBankVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;

@Api(tags = "AITM线下付款记录")
@Controller

@RequestMapping("/linerecharge")
@Slf4j
public class LineRechargeRecordController {

    @Autowired
    private LineRechargeRecordService lineRechargeRecordService;

    @Autowired
    private BankAccountMethodConfiguration bankAccountMethodConfiguration;

    @Autowired
    private TransferBankService transferBankService;

    @ApiOperation("匯款是否打開")
    @GetMapping("/receiveFlag")
    @ResponseBody
    @Login
    public Result<Boolean> receiveFlag() {
        return Result.createSuccessData(lineRechargeRecordService.receiveFlag());
    }

    @ApiOperation("收款信息")
    @GetMapping("/receiveInfo")
    @ResponseBody
    @Login
    public Result<ImLineRechargeRecordVo> receiveInfo() {
        return Result.createSuccessData(lineRechargeRecordService.receiveInfo(new ImLineRechargeRecordVo()));
    }

    @ApiOperation(value = "提交", response = ImLineRechargeRecordVo.class)
    @PostMapping("/save")
    @ResponseBody
    @Login
    public Result saveLineRechargeRecord(@RequestBody LineRechargeDTO lineRechargeDTO, @ApiIgnore @LoginUser Long loginUserId) {
        return lineRechargeRecordService.saveLineRechargeRecord(lineRechargeDTO, loginUserId);
    }


    @ApiOperation("线下充值记录")
    @GetMapping("/rechargeRecord")
    @ResponseBody
    @Login
    public Result lineRechargeRecord(@RequestParam(defaultValue = "1") int pageNo, @ApiIgnore @LoginUser Long loginUserId) {
        return lineRechargeRecordService.getLineRechargeRecordList(loginUserId, pageNo);
    }

    @ApiOperation("回调接口")
    @RequestMapping(value = "callback",method = {RequestMethod.GET,RequestMethod.POST})
    @ResponseBody
    public String callback(@RequestBody Map<String, String> params) {
        log.info("凯基回调数据=====" + JSONObject.toJSONString(params));
        Result responseData = (Result) bankAccountMethodConfiguration.getVirtualAccountService(BankAccountType.KJ.getCode()).callback(JSONObject.toJSONString(params));
        return responseData.getCode() + "";
    }

    @ApiOperation("回调接口")
    @RequestMapping(value = "/{type}/callback",method = {RequestMethod.GET,RequestMethod.POST})
    @ResponseBody
    public Object callback(HttpServletRequest request, @PathVariable String type) {
        Map<String, String> params = commonHttpRequestParamConvert(request);
		log.info("{}银行回调数据====={}", type, JSONObject.toJSONString(params));
		if (params.isEmpty()) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		Object responseData = bankAccountMethodConfiguration.getVirtualAccountService(type).callback(JSONObject.toJSONString(params));
        log.info("{}系统处理响应数据====={}", type, JSONObject.toJSONString(responseData));
        return responseData;
    }

    /**
     * 通用请求格式转换
     * @param httpServletRequest
     * @return
     */
    public Map<String, String> commonHttpRequestParamConvert(HttpServletRequest httpServletRequest) {
        Map<String, String> params = new HashMap<>();
        try {
            Map<String, String[]> requestParams = httpServletRequest.getParameterMap();
            if (requestParams != null && !requestParams.isEmpty()) {
                requestParams.forEach((key, value) -> params.put(key, value[0]));
            } else {
                StringBuilder paramSb = new StringBuilder();
                try {
                    String str = "";
                    BufferedReader br = httpServletRequest.getReader();
                    while((str = br.readLine()) != null){
                        paramSb.append(str);
                    }
                } catch (Exception e) {
                    log.error("httpServletRequest get requestbody error, cause : " + e);
                }
                if (paramSb.length() > 0) {
                    JSONObject paramJsonObject = JSON.parseObject(paramSb.toString());
                    if (paramJsonObject != null && !paramJsonObject.isEmpty()) {
                        paramJsonObject.forEach((key, value) -> params.put(key, String.valueOf(value)));
                    }
                }
            }
        } catch (Exception e) {
            log.error("commonHttpRequestParamConvert error, cause : " + e);
        }
        return params;
    }

    @Login
    @ApiOperation("汇款银行卡列表")
    @GetMapping("/transferBankList")
    @ResponseBody
    public Result<PgPage<Map<String,Object>>> transferBankList(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(required = false,defaultValue = "0") Integer bankType, @RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "16") int pageSize) {
        return transferBankService.getTransferBankList(loginUserId,bankType, pageNo, pageSize);
    }

	@Login
	@ApiOperation("支付方式列表")
	@GetMapping("/payTypeList")
	@ResponseBody
	public Result<PgPage<TransferBankVO>> payTypeList(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(required = false, defaultValue = "0") Integer bankType, @RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "16") int pageSize) {
		return transferBankService.payTypeList(loginUserId, bankType, pageNo, pageSize);
	}

    @Login
    @ApiOperation("汇款最高限额")
    @GetMapping("/getMaxRemittanceLimit")
    @ResponseBody
    public Result getMaxRemittanceLimit() {
        return transferBankService.getMaxRemittanceLimit();
    }

    @Login
    @ApiOperation("查看券码")
    @GetMapping("/viewCouponCode")
    @ResponseBody
    public Result viewCouponCode(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long remittanceId) {
        return lineRechargeRecordService.viewCouponCode(loginUserId, remittanceId);
    }

    @Login
    @ApiOperation("上传票据")
    @PostMapping("/uploadBill")
    @ResponseBody
    public Result uploadBill(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LineRechargeBillDTO dto) {
        return lineRechargeRecordService.uploadBill(loginUserId, dto);
    }

	@Login
	@ApiOperation("详情")
	@PostMapping("/detail")
	@ResponseBody
	public Result<LineRechargeRecord> detail(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LineRechargeBillDTO dto) {
		return Result.data(lineRechargeRecordService.lambdaQuery()
			.eq(Func.isNotEmpty(dto.getRemittanceId()), LineRechargeRecord::getId, dto.getRemittanceId())
			.eq(Func.isNotBlank(dto.getOrderId()), LineRechargeRecord::getFlowNo, dto.getOrderId())
			.eq(LineRechargeRecord::getUserId, loginUserId)
			.one());
	}

	@Login
	@ApiOperation(value = "取消订单", notes = "传remittanceId")
	@PostMapping("/cancelOrder")
	@ResponseBody
	public Result cancelOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LineRechargeBillDTO dto) {
		return lineRechargeRecordService.cancelOrder(loginUserId, dto);
	}

	@Login
	@ApiOperation(value = "确认付款", notes = "传remittanceId")
	@PostMapping("/confirmPayment")
	@ResponseBody
	public Result confirmPayment(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LineRechargeBillDTO dto) {
		return lineRechargeRecordService.confirmPayment(loginUserId, dto);
	}

	@ApiOperation(value = "生成LinePay订单", notes = "传LinePayRemittanceDTO")
	@PostMapping("/generateLinePayOrder")
	@ResponseBody
	public Result generateLinePayOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LinePaymentDTO dto) {
		return lineRechargeRecordService.generateLinePayOrder(loginUserId, dto);
	}

	@ApiOperation(value = "LinePay回调", notes = "传orderId, transactionId")
	@GetMapping("/linePayCallback")
	@ResponseBody
	public Result linePayCallback(@RequestParam String orderId, @RequestParam String transactionId) {
		return lineRechargeRecordService.linePayCallback(orderId, transactionId, false);
	}

	@ApiOperation(value = "LinePay回调页面", notes = "传orderId, transactionId")
	@GetMapping("/linePayCallbackPage")
	@ResponseBody
	public Result linePayCallbackPage(@RequestParam String orderId, @RequestParam String transactionId) {
		return lineRechargeRecordService.linePayCallback(orderId, transactionId, true);
	}

	@ApiOperation("校验每月汇款限额")
	@PostMapping("/checkMonthLimit")
	@ResponseBody
	public Result checkMonthLimit(@RequestBody LineRechargeDTO lineRechargeDTO) {
		return lineRechargeRecordService.checkMonthLimit(lineRechargeDTO);
	}

	@ApiOperation("獲取未支付充值訂單ID")
	@GetMapping("/getUnpaidRechargeRecordId")
	@ResponseBody
	public Result getUnpaidRechargeRecordId(@ApiIgnore @LoginUser Long loginUserId, @RequestParam String remittanceType) {
		return Result.createSuccessData(lineRechargeRecordService.getUnpaidRechargeRecordId(loginUserId, remittanceType));
	}

}
