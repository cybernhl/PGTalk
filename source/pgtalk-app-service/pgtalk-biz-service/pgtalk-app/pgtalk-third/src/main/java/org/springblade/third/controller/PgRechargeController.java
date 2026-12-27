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
import org.springblade.third.model.vo.RechargeOrderVO;
import org.springblade.third.service.*;
import org.springblade.third.utils.ApiUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Objects;

/**
 * PG線下儲值控制器
 *
 * @author Tyd
 * @date 2020/08/21 10:24
 */
@Api(tags = "Pg線下儲值")
@Controller
@RequestMapping("/pgRecharge")

public class PgRechargeController {

    @Autowired
    private RechargePayService rechargePayService;


    @ThirdSign(type = AuthType.MERCHANT)
    @ApiOperation("儲值下单")
    @PostMapping("/recharge/order")
    @ResponseBody
	public ApiResult<RechargeOrderVO> order(@RequestBody CommonRequestDTO dto) {
		PgRechargeOrderDTO pgRechargeOrderDTO = JSONObject.parseObject(dto.getInput_Data(), PgRechargeOrderDTO.class);
        return rechargePayService.generateRechargeOrder(pgRechargeOrderDTO);
    }

	@ThirdSign(type = AuthType.MERCHANT)
	@ApiOperation("儲值確認")
	@PostMapping("/recharge/confirm")
	@ResponseBody
	public ApiResult<RechargeOrderVO> confirm(@RequestBody CommonRequestDTO dto) {
		PgRechargeOrderDTO pgRechargeOrderDTO = JSONObject.parseObject(dto.getInput_Data(), PgRechargeOrderDTO.class);
		return rechargePayService.confirmRecharge(pgRechargeOrderDTO);
	}

	@ThirdSign(type = AuthType.MERCHANT)
	@ApiOperation("儲值取消")
	@PostMapping("/recharge/cancel")
	@ResponseBody
	public ApiResult<RechargeOrderVO> cancel(@RequestBody CommonRequestDTO dto) {
		PgRechargeOrderDTO pgRechargeOrderDTO = JSONObject.parseObject(dto.getInput_Data(), PgRechargeOrderDTO.class);
		return rechargePayService.cancelRecharge(pgRechargeOrderDTO);
	}

	@ThirdSign(type = AuthType.MERCHANT)
	@ApiOperation("查詢儲值記錄")
	@PostMapping("/recharge/query")
	@ResponseBody
	public ApiResult<RechargeOrderVO> query(@RequestBody CommonRequestDTO dto) {
		PgRechargeOrderDTO pgRechargeOrderDTO = JSONObject.parseObject(dto.getInput_Data(), PgRechargeOrderDTO.class);
		return rechargePayService.queryRechargeRecord(pgRechargeOrderDTO);
	}
}
