package org.springblade.finance.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.vo.ComplaintDiscountVO;
import org.springblade.finance.service.ConsumerDiscountActivityService;
import org.springblade.finance.service.TransformAaService;
import org.springblade.finance.service.TransformService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.entity.Transform;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.math.BigDecimal;

@Api(tags = "转账")
@Controller
@RequestMapping(value = "/transfer", method = {RequestMethod.GET, RequestMethod.POST})

public class TransferController {

	@Autowired
	private TransformService transService;

	@Autowired
	private TransformAaService transformAaService;

	@Autowired
	private ConsumerDiscountActivityService consumerDiscountActivityService;

	@Autowired
	private TransformService transformService;

	@ApiOperation("创建收款码")
	@Login
	@RequestMapping("/createReceipt")
	@ResponseBody
	public Result createReceipt(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") BigDecimal amount) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		return transService.createReceipt(user, amount);
	}

	@ApiOperation("创建付款码")
	@Login
	@RequestMapping("/createPayment")
	@ResponseBody
	public Result createPayment(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") BigDecimal amount) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		return transService.createPayment(user, amount);
	}

	@ApiOperation("二维码收款")
	@Login
	@RequestMapping("/postPayment")
	@ResponseBody
	public Result postPayment(@ApiIgnore @LoginUser Long loginUserId,
							  @ApiParam(name="destId", value="收款人Id", required=true) @RequestParam(defaultValue = "0") long destId,
							  @ApiParam(name="amount", value="支付金额", required=true) @RequestParam(defaultValue = "0") BigDecimal amount,
							  @ApiParam(name="payPwd", value="支付密码", required=true) @RequestParam(defaultValue = "") String payPwd,
							  @ApiParam(name="couponId", value="優惠券ID", required=true) @RequestParam(defaultValue = "") String couponId,
							  @ApiParam(name="usePt", value="是否使用PT折扣", required=true) @RequestParam(defaultValue = "0") Integer usePt) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		return transformService.qrCodeTransfer(user, destId, payPwd, amount,usePt, couponId);
	}

	@ApiOperation("创建转账")
	@Login
	@RequestMapping("/createTransfer")
	@ResponseBody
	public Result createTransfer(String msg,
								 BigDecimal amount, @ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long destId, String payPwd,
								 @RequestParam(defaultValue = "0") long groupId) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		return transformService.createTransfer(user, msg, amount, destId, payPwd, groupId);
	}

	@ApiOperation("创建转账")
	@Login
	@RequestMapping("/createTransferNew")
	@ResponseBody
	public Result createTransferNew(String msg,
									BigDecimal amount,
									@ApiIgnore @LoginUser Long loginUserId,
									@RequestParam(defaultValue = "0") long destId,
									String payPwd,
									@RequestParam(defaultValue = "0") long groupId,
									@RequestParam(defaultValue = "") String version) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		return transService.createTransferNew(user, msg, amount, destId, payPwd, groupId, version);
	}

	@ApiOperation("确认转账")
	@Login
	@RequestMapping("/confimTransfer")
	@ResponseBody
	public Result confirmTransfer(@ApiIgnore @LoginUser Long loginUserId,
								  @RequestParam(defaultValue = "0") long transId,
								  @RequestParam(defaultValue = "") String version) {
		return transService.confirmTransfer(loginUserId, transId, version);
	}

	@Login
	@RequestMapping("/viewTransfer")
	@ResponseBody
	@ApiOperation(value = "查询转账详情")
	public Result<Transform> viewTransfer(@RequestParam(defaultValue = "0") long transId) {
		return Result.createSuccessData(transService.getById(transId));
	}

	@Login
	@RequestMapping("/aaTrans")
	@ResponseBody
	@ApiOperation(value = "发起AA支付")
	public Result aaTrans(@ApiIgnore @LoginUser Long loginUserId, int destType, long destId, String msg,
						  BigDecimal totalAmount, int counts) throws IOException {
		return transformAaService.aaTrans(loginUserId, destType, destId, msg, totalAmount, counts);
	}


	@Login
	@RequestMapping("/aaTransPay")
	@ResponseBody
	@ApiOperation(value = "AA支付付款")
	public Result aaTransPay(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long destId,
							 @RequestParam(defaultValue = "0") BigDecimal amount, @RequestParam(defaultValue = "") String payPwd,
							 @RequestParam(defaultValue = "0") long transId) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		return transformAaService.aaTransPay(user, destId, transId, payPwd);
	}

	@Login
	@RequestMapping("/aaTransDetail")
	@ResponseBody
	@ApiOperation(value = "转账详情")
	public Result aaTransDetail(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long transId) {
		return transformAaService.aaTransDetail(loginUserId, transId);
	}

	@Login
	@PostMapping("/calculateDiscount")
	@ResponseBody
	@ApiOperation(value = "计算折扣")
	public Result<ComplaintDiscountVO> calculateDiscount(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long destId,
														 @RequestParam(defaultValue = "0") Integer type) {
		return consumerDiscountActivityService.calculateDiscount(loginUserId, destId, type);
	}
}
