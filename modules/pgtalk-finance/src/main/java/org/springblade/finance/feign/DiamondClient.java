package org.springblade.finance.feign;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.service.IDiamondPurchaseProductService;
import org.springblade.finance.service.IDiamondPurchaseRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.entity.DiamondPurchaseProduct;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.enums.DiamondChangeDesc;
import org.springblade.im.finance.enums.LineRechargeStatus;
import org.springblade.im.finance.enums.PayModelEnums;
import org.springblade.im.finance.feign.IDiamondClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 大车队
 *
 * @author Tyd
 * @date 2021/10/26 15:06
 */
@Slf4j
@ApiIgnore()
@RestController
@AllArgsConstructor
public class DiamondClient implements IDiamondClient {

	@Autowired
	private IDiamondPurchaseProductService diamondPurchaseProductService;
	@Autowired
	private IDiamondPurchaseRecordService diamondPurchaseRecordService;

	@Override
	public R<DiamondPurchaseProduct> getDiamondPurchaseProduct(Long productId) {
		DiamondPurchaseProduct diamondPurchaseProduct = diamondPurchaseProductService.getById(productId);
		if (Func.isEmpty(diamondPurchaseProduct)) {
			return R.fail(TipConstant.PRODUCT_NOT_EXIT);
		}
		return R.data(diamondPurchaseProduct);
	}

	@Override
	public R<DiamondPurchaseRecord> getDiamondPurchaseRecord(String transactionId) {
		DiamondPurchaseRecord recordByTransactionId = diamondPurchaseRecordService.getRecordByTransactionId(transactionId);
		if (Func.isEmpty(recordByTransactionId)) {
			return R.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		return R.data(recordByTransactionId);
	}

	@Override
	public void updateDiamondPurchaseRecordStatus(String orderNo, Integer code) {
		diamondPurchaseRecordService.update(Wrappers.<DiamondPurchaseRecord>lambdaUpdate()
			.eq(DiamondPurchaseRecord::getTransactionId, orderNo).eq(DiamondPurchaseRecord::getPayModel, PayModelEnums.信用卡.getValue())
			.set(code == 501, DiamondPurchaseRecord::getStatus, LineRechargeStatus.CANCEL.getCode())
			.set(code == 502, DiamondPurchaseRecord::getStatus, LineRechargeStatus.FILE.getCode())
			.set(DiamondPurchaseRecord::getUpdateTime, LocalDateTime.now())
		);
	}

	@Override
	public R<Long> saveDiamondPurchaseRecord(DiamondPurchaseRecord diamondPurchaseRecord) {
		boolean save = diamondPurchaseRecordService.save(diamondPurchaseRecord);
		if (save) {
			return R.data(diamondPurchaseRecord.getId());
		}
		return R.status(false);
	}

	@Override
	public R diamondCreditCardPaySuccess(DiamondPurchaseRecord diamondPurchaseRecord) {
		return R.status(diamondPurchaseRecordService.updateRecord(diamondPurchaseRecord));
	}

	@Override
	public R<Long> saveActivityRecords(Long userId, String recordId, BigDecimal amount,Long flowId) {
		return R.data(diamondPurchaseRecordService.saveActivityRecords(userId,recordId,amount,flowId, 6, DiamondChangeDesc.購點贈送.name(), ""));
	}
}
