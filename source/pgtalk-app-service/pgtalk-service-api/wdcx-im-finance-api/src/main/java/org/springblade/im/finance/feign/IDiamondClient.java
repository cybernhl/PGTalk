package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.DiamondPurchaseProduct;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_FINANCE_NAME
)
public interface IDiamondClient {

	String API_PREFIX = "/client";
	String GET_DIAMOND_PURCHASE_PRODUCT = API_PREFIX + "/get-diamond-purchase-product";
	String GET_DIAMOND_PURCHASE_RECORD = API_PREFIX + "/get-diamond-purchase-record";
	String SAVE_DIAMOND_PURCHASE_RECORD = API_PREFIX + "/save-diamond-purchase-record";
	String DIAMOND_CREDIT_CARD_PAY_SUCCESS = API_PREFIX + "/diamond-credit-card-pay-success";
	String UPDATE_DIAMOND_PURCHASE_RECORD_STATUS = API_PREFIX + "/update-diamond-purchase-record-status";
	String SAVER_ACTIVITY_ECORDS = API_PREFIX + "/save-activity-records";

	@PostMapping(GET_DIAMOND_PURCHASE_PRODUCT)
	R<DiamondPurchaseProduct> getDiamondPurchaseProduct(@RequestParam Long productId);

	@PostMapping(GET_DIAMOND_PURCHASE_RECORD)
	R<DiamondPurchaseRecord> getDiamondPurchaseRecord(@RequestParam String transactionId);

	@PostMapping(UPDATE_DIAMOND_PURCHASE_RECORD_STATUS)
	void updateDiamondPurchaseRecordStatus(@RequestParam String orderNo, @RequestParam Integer code);

	@PostMapping(SAVE_DIAMOND_PURCHASE_RECORD)
	R<Long> saveDiamondPurchaseRecord(@RequestBody DiamondPurchaseRecord diamondPurchaseRecord);

	@PostMapping(DIAMOND_CREDIT_CARD_PAY_SUCCESS)
	R diamondCreditCardPaySuccess(@RequestBody DiamondPurchaseRecord diamondPurchaseRecord);

	@PostMapping(SAVER_ACTIVITY_ECORDS)
	R<Long> saveActivityRecords(@RequestParam Long userId,@RequestParam String recordId,@RequestParam BigDecimal amount,@RequestParam Long flowId);
}
