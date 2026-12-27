package org.springblade.third.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.third.entity.DeliveryConfig;
import org.springblade.im.third.vo.DeliveryOrderDetailVO;
import org.springblade.third.model.lalamove.dto.LaLaMoveDeliveryOrderDTO;
import org.springblade.third.model.lalamove.dto.LalaMoveOperateDTO;
import org.springblade.im.third.vo.DeliveryQuotationOrderVO;
import org.springblade.third.service.IDeliveryConfigService;
import org.springblade.third.service.IDeliveryOrderService;
import org.springblade.third.service.IDeliveryRegulationService;
import org.springblade.third.service.LalaMoveApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;

/**
 * LaLaMove外送
 *
 * @author Tyd
 * @date 2020/12/25 17:43
 */
@Slf4j
@Api(tags = "LaLaMove外送")
@RestController
@RequestMapping("/lalamove")
public class LalaMoveController {

	@Autowired
	private LalaMoveApiService lalaMoveApiService;

    @Autowired
    private IDeliveryConfigService deliveryConfigService;

	@Autowired
	private IDeliveryOrderService deliveryOrderService;

	@Autowired
	private IDeliveryRegulationService deliveryRegulationService;

	@ApiOperation("同意服务条款")
	@PostMapping("agreeRegulation")
	@ResponseBody
	public Result<String> agreeRegulation(@ApiIgnore @LoginUser Long loginUserId) {
		boolean agree = deliveryRegulationService.isAgree(loginUserId);
		if (agree) {
			return Result.success(TipConstant.SUCCESS);
		}
		boolean success = deliveryRegulationService.saveRegulation(loginUserId);
		if (success) {
			return Result.success(TipConstant.SUCCESS);
		}
		return Result.error(TipConstant.ERROR);
	}

	@ApiOperation("是否已经同意服务条款")
	@GetMapping("getIsAgree")
	@ResponseBody
	public Result<Boolean> getIsAgree(@ApiIgnore @LoginUser Long loginUserId) {
		boolean agree = deliveryRegulationService.isAgree(loginUserId);
		return Result.data(agree);
	}

	@ApiOperation("外送配置")
	@GetMapping("/deliveryConfig")
	@ResponseBody
	public Result<List<DeliveryConfig>> deliveryConfig() {
		return deliveryConfigService.getDeliveryConfigList();
	}

	@ApiOperation("报价")
	@PostMapping("/quotations")
	@ResponseBody
	public Result<DeliveryQuotationOrderVO> quotations(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LaLaMoveDeliveryOrderDTO dto) {
		return deliveryOrderService.generateOrderQuotation(loginUserId, dto, false);
	}

    @ApiOperation("生成订单")
    @PostMapping("/generateOrderQuotation")
    @ResponseBody
    public Result<DeliveryQuotationOrderVO> generateOrderQuotation(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LaLaMoveDeliveryOrderDTO dto) {
        return deliveryOrderService.generateOrderQuotation(loginUserId, dto, true);
    }

	@ApiOperation("PGP支付下单")
	@PostMapping("/payPgp")
	@ResponseBody
	@RedisLock(value = "DeliveryServicePayOrderLock:", param = "#loginUserId")
	public Result payPgp(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LalaMoveOperateDTO dto) {
		return deliveryOrderService.payOrder(loginUserId, dto);
	}

	@ApiOperation("加小费")
	@PostMapping("/tips")
	@ResponseBody
	@RedisLock(value = "DeliveryServiceLock:", param = "#loginUserId")
	public Result tips(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LalaMoveOperateDTO dto) {
		return deliveryOrderService.addTips(loginUserId, dto);
	}

	@ApiOperation("取消订单")
	@PostMapping("/cancel")
	@ResponseBody
	public Result cancel(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LalaMoveOperateDTO dto) {
		return deliveryOrderService.cancelOrder(loginUserId, dto);
	}

	@ApiOperation("订单列表")
	@GetMapping("/orders")
	@ResponseBody
	public Result<PgPage<DeliveryOrderDetailVO>> orderList(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(required = false) String address, @RequestParam(defaultValue = "0") @ApiParam(value = "状态 0 上货中 1 已完成 2 已取消") Integer orderStatus, @RequestParam(defaultValue = "1") Integer pageNo) {
		return deliveryOrderService.orderList(loginUserId, address, orderStatus, pageNo);
	}

	@ApiOperation("订单详情")
	@GetMapping("/detail")
	@ResponseBody
	public Result<DeliveryOrderDetailVO> orderDetail(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long orderId) {
		return deliveryOrderService.orderDetail(loginUserId, orderId);
	}

	@ApiOperation("状态通知")
	@PostMapping("/notify")
	@ResponseBody
	public Result notify(@RequestBody(required = false) Map<String,Object> params) {
		return lalaMoveApiService.notify(params);
	}
}
