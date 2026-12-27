package org.springblade.third.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.entity.CallTaxiRecord;
import org.springblade.third.model.taxi.dto.CallOrderDTO;
import org.springblade.third.model.taxi.dto.OrderOperateDTO;
import org.springblade.third.model.taxi.dto.TaxiYellowEstimatedFareDTO;
import org.springblade.third.service.CallTaxiService;
import org.springblade.third.service.ICallTaxiRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;

/**
 * 大車隊叫車服務
 *
 * @author Tyd
 * @date 2020/12/25 17:43
 */
@Slf4j
@Api(tags = "大車隊叫車服務")
@RestController
@RequestMapping("/callTaxi")
public class CallTaxiController {

	@Autowired
	private CallTaxiService callTaxiService;

	@Autowired
	private ICallTaxiRecordService callTaxiRecordService;

	@ApiOperation("授權")
	@PostMapping("/authorize")
	public Result authorize(@ApiIgnore @LoginUser Long loginUserId) {
		return callTaxiService.authorize(loginUserId);
	}

	@ApiOperation("小黃車报价")
	@PostMapping("/getYellowTaxiEstimatedFare")
	public Result<Map<String,Object>> getYellowTaxiEstimatedFare(@ApiIgnore @LoginUser Long loginUserId, @RequestBody TaxiYellowEstimatedFareDTO dto) {
		return callTaxiService.getYellowTaxiEstimatedFare(loginUserId, dto);
	}

	@ApiOperation("呼叫小黃車")
	@PostMapping("/callYellowTaxi")
	public Result<String> callYellowTaxi(@ApiIgnore @LoginUser Long loginUserId, @RequestBody CallOrderDTO order) {
		return callTaxiService.callYellowTaxi(loginUserId, order);
	}

	@ApiOperation("獲取訂單列表")
	@GetMapping("/getOrderList")
	public Result<PgPage<CallTaxiRecord>> getOrderList(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
		return Result.data(callTaxiRecordService.getOrderList(loginUserId, pageDTO));
	}

	@ApiOperation("獲取訂單詳情")
	@GetMapping("/getOrderDetail")
	public Result<CallTaxiRecord> getOrderDetail(@ApiIgnore @LoginUser Long loginUserId, @RequestParam String orderId) {
		return Result.data(callTaxiRecordService.getCallTaxiOrder(loginUserId, orderId));
	}

	@ApiOperation("取消訂單")
	@PostMapping("/cancelOrder")
	public Result cancelOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody OrderOperateDTO order) {
		return callTaxiService.cancelOrder(loginUserId, order);
	}

	@ApiOperation("乘客未上車")
	@PostMapping("/isNotInCar")
	public Result isNotInCar(@ApiIgnore @LoginUser Long loginUserId, @RequestBody OrderOperateDTO order) {
		return callTaxiService.isNotInCar(loginUserId, order);
	}

	@ApiOperation("獲取行程中訂單")
	@GetMapping("/getLastItineraryOrder")
	public Result getLastItineraryOrder(@ApiIgnore @LoginUser Long loginUserId) {
		CallTaxiRecord lastItineraryOrder = callTaxiRecordService.getLastItineraryOrder(loginUserId);
		boolean empty = Func.isEmpty(lastItineraryOrder);
		return Result.data(Kv.create().set("orderId", empty ? "" : lastItineraryOrder.getOrderId()).set("traState", empty ? "" : lastItineraryOrder.getTraState()));
	}

	@ApiOperation("城市列表")
	@GetMapping("/getCityId")
	public Result<Map<String,String>> getCityId() {
		return Result.data(callTaxiService.getCityId());
	}
}
