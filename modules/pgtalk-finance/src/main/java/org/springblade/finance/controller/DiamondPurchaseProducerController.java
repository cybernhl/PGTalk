package org.springblade.finance.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.dto.*;
import org.springblade.finance.model.vo.ExchangeVO;
import org.springblade.finance.model.vo.ProductListVO;
import org.springblade.finance.service.IDiamondActivityService;
import org.springblade.finance.service.IDiamondPurchaseProductService;
import org.springblade.finance.service.IDiamondPurchaseRecordService;
import org.springblade.finance.service.WalletService;
import org.springblade.im.finance.entity.DiamondActivity;
import org.springblade.im.finance.entity.DiamondPurchaseProduct;
import org.springblade.im.finance.entity.Wallet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.rmi.ServerException;
import java.util.List;

/**
 * @author Tyd
 * @date 2021/06/22 17:47
 */
@Api(tags = "鑽石產品")
@RestController
@RequestMapping("/diamond-purchase-product")
public class DiamondPurchaseProducerController {

	@Autowired
	private IDiamondPurchaseProductService diamondPurchaseProductService;
	@Autowired
	private IDiamondPurchaseRecordService diamondPurchaseRecordService;
	@Autowired
	private WalletService walletService;
	@Autowired
	private IDiamondActivityService diamondActivityService;

	@ApiOperation("获取产品列表")
	@GetMapping("getProductList")
	public Result<ProductListVO> getProductList(@ApiIgnore @LoginUser Long loginUserId, @Valid DiamondProductDTO diamondProductDTO) {
		Long activityId = 0L;
		String title = "購買鑽石";
		int ios = 2;
		if (diamondProductDTO.getAppType() != ios) {
			DiamondActivity diamondActivity = diamondActivityService.enabledDiamondActivity();
			if (Func.isNotEmpty(diamondActivity)) {
				activityId = diamondActivity.getId();
				title = diamondActivity.getTitle();
			}
		}
		List<DiamondPurchaseProduct> list = diamondPurchaseProductService.getProducerList(diamondProductDTO.getAppType(), activityId);
		BigDecimal remainDiamonds = BigDecimal.ZERO;
		BigDecimal remainPGP = BigDecimal.ZERO;
		BigDecimal remainPT = BigDecimal.ZERO;
		// 钻石余额
		Wallet wallet = walletService.getWallet(loginUserId);
		if (wallet != null) {
			remainDiamonds = wallet.getDiamond();
			remainPGP = wallet.getMoney();
			remainPT = wallet.getPtMoney();
		}
		return Result.data(new ProductListVO()
			.setTitle(title)
			.setDiamondPurchaseProductList(list)
			.setRemainDiamonds(remainDiamonds)
			.setRemainPGP(remainPGP)
			.setRemainPT(remainPT)
		);
	}

	@Login
	@ApiOperation("苹果支付回调")
	@PostMapping("/applePayCallBack")
	public Result applePayCallBack(@ApiIgnore @LoginUser Long loginUserId, @RequestBody ApplePayDTO applePay) {
		return diamondPurchaseRecordService.applePayCallBack(applePay,loginUserId);
	}

	@ApiOperation("获取苹果内购钻石订单")
	@PostMapping("purchase")
	public Result<String> getPurchaseOrder(@ApiIgnore @LoginUser Long loginUserId, @Valid @RequestBody PurchaseOrderDTO purchaseOrderDTO) throws ServerException {
		return diamondPurchaseRecordService.buildPurchaseOrder(loginUserId, purchaseOrderDTO);
	}

	@ApiOperation("PGP兑换钻石")
	@PostMapping("exchange")
	public Result<ExchangeVO> exchange(@ApiIgnore @LoginUser Long loginUserId, @Valid @RequestBody ExchangeDTO exchangeDTO) {
		return diamondPurchaseRecordService.exchange(loginUserId, exchangeDTO.getId(),exchangeDTO.getPayPwd(),exchangeDTO.getExchangeType());
	}


	@ApiOperation("购买钻石")
	@PostMapping("saveLineRechargeRecord")
	public Result saveLineRechargeRecord(@ApiIgnore @LoginUser Long loginUserId, @Valid @RequestBody DiamondPurchaseDTO diamondPurchaseDTO) {
		return diamondPurchaseRecordService.saveLineRechargeRecord(diamondPurchaseDTO,loginUserId);
	}

	@ApiOperation(value = "生成LinePay订单", notes = "传LinePayRemittanceDTO")
	@PostMapping("/generateLinePayOrder")
	@ResponseBody
	public Result generateLinePayOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LinePaymentDTO dto) {
		return diamondPurchaseRecordService.generateLinePayOrder(loginUserId, dto);
	}

	@ApiOperation(value = "LinePay回调", notes = "传orderId, transactionId")
	@GetMapping("/linePayCallback")
	@ResponseBody
	public Result linePayCallback(@RequestParam String orderId, @RequestParam String transactionId) {
		return diamondPurchaseRecordService.linePayCallback(orderId, transactionId);
	}

	@ApiOperation(value = "生成PiPay订单", notes = "传LinePaymentDTO")
	@PostMapping("/generatePiPayOrder")
	@ResponseBody
	public Result generatePiPayOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LinePaymentDTO dto) {
		return diamondPurchaseRecordService.generatePiPayOrder(loginUserId, dto);
	}

	@ApiOperation(value = "是否贈送鑽石資格", notes = "传LinePaymentDTO")
	@PostMapping("/checkGiveQualifications")
	@ResponseBody
	public Result checkGiveQualifications(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long activityId, @RequestParam BigDecimal money) {
		return Result.data(diamondActivityService.checkGiveQualifications(loginUserId, activityId, money));
	}
}
