package org.springblade.finance.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.dto.DiamondPurchaseRecordPageDTO;
import org.springblade.finance.model.dto.LineRechargeBillDTO;
import org.springblade.finance.service.IDiamondPurchaseRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;

/**
 * @author Tyd
 * @date 2021/06/22 17:47
 */
@Api(tags = "鑽石购买记录")
@RestController
@RequestMapping("/diamond-purchase-record")

public class  DiamondPurchaseRecordController {

	@Autowired
	private IDiamondPurchaseRecordService diamondPurchaseRecordService;

	@ApiOperation("购买记录列表")
	@GetMapping("getRecordList")
	public Result<PgPage<DiamondPurchaseRecord>> getRecordList(@ApiIgnore @LoginUser Long loginUserId, @Valid DiamondPurchaseRecordPageDTO pageDTO) {
		PgPage<DiamondPurchaseRecord> page = diamondPurchaseRecordService.getRecordList(loginUserId, pageDTO.getPageNo(), pageDTO.getPageSize(), pageDTO.getDestType());
		return Result.data(page);
	}

	@ApiOperation("通過交易ID獲取詳情")
	@GetMapping("getDiamondPurchaseDetail")
	public Result<DiamondPurchaseRecord> getDiamondPurchaseDetail(@ApiIgnore @LoginUser Long loginUserId, @RequestParam String orderId) {
		DiamondPurchaseRecord transaction = diamondPurchaseRecordService.getRecordByTransactionId(orderId);
		if (Func.isNotEmpty(transaction) && loginUserId.equals(transaction.getUserId())) {
			return Result.data(transaction);
		}
		return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
	}

	@ApiOperation("通過訂單ID獲取詳情")
	@GetMapping("detail")
	public Result<DiamondPurchaseRecord> getDiamondPurchaseDetail(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long orderId) {
		DiamondPurchaseRecord transaction = diamondPurchaseRecordService.getById(orderId);
		if (Func.isNotEmpty(transaction) && loginUserId.equals(transaction.getUserId())) {
			return Result.data(transaction);
		}
		return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
	}

	@ApiOperation("上传票据")
	@PostMapping("/uploadBill")
	@ResponseBody
	public Result uploadBill(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LineRechargeBillDTO dto) {
		return diamondPurchaseRecordService.uploadBill(loginUserId, dto);
	}

	@ApiOperation("獲取未支付充值訂單ID")
	@GetMapping("/getUnpaidConvenienceStoreRechargeRecordId")
	@ResponseBody
	public Result<Long> getUnpaidConvenienceStoreRechargeRecordId(@ApiIgnore @LoginUser Long loginUserId, @RequestParam String remittanceType) {
		return Result.createSuccessData(diamondPurchaseRecordService.getUnpaidConvenienceStoreRechargeRecordId(loginUserId, remittanceType));
	}

	@ApiOperation(value = "取消订单", notes = "传orderId")
	@GetMapping("/cancelOrder")
	@ResponseBody
	public Result cancelOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long orderId) {
		return diamondPurchaseRecordService.cancelOrder(loginUserId, orderId);
	}

	@ApiOperation("查看券码")
	@GetMapping("/viewCouponCode")
	@ResponseBody
	public Result viewCouponCode(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long orderId) {
		return diamondPurchaseRecordService.viewCouponCode(loginUserId, orderId);
	}

}
