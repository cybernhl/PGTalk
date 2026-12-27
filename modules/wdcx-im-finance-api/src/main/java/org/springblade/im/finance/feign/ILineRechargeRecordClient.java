package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Tyd
 * @date 2021/04/28 11:20
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_FINANCE_NAME
)
public interface ILineRechargeRecordClient {

	String API_PREFIX = "/client";
	String sendRechargeNotification = API_PREFIX + "/sendRechargeNotification";
	String GET_LINE_RECHARGE_BY_FLOW_NO = API_PREFIX + "/get-line-recharge-by-flow-no";
	String SAVE_LINE_RECHARGE_RECORD = API_PREFIX + "/save-line-recharge-record";
	String UPDATE_LINE_RECHARGE_RECORD_STATUS = API_PREFIX + "/update-line-recharge-record-status";
	String BUY_PGP_CREDIT_CARD_PAY_SUCCESS = API_PREFIX + "/buy-pgp-credit-card-pay-success";
	String GET_LINE_RECHARGE_RECORD_LIST = API_PREFIX + "/get-line-recharge-record-list";
	String GET_LIST_BY_USERID = API_PREFIX + "/get-list-by-userid";

	@GetMapping(value = sendRechargeNotification)
	void sendRechargeNotification(
		@RequestParam("userId") Long userId,
		@RequestParam("type") String type,
		@RequestParam("amount") BigDecimal amount);

	@GetMapping(GET_LINE_RECHARGE_BY_FLOW_NO)
	R<LineRechargeRecord> getLineRechargeByFlowNo(@RequestParam String flowNo, @RequestParam Integer payStatus);

	@PostMapping(SAVE_LINE_RECHARGE_RECORD)
	R<Long> saveLineRechargeRecord(@RequestBody LineRechargeRecord lineRechargeRecord);

	@PostMapping(UPDATE_LINE_RECHARGE_RECORD_STATUS)
	void updateLineRechargeRecordStatus(@RequestParam String orderNo, @RequestParam Integer code);

	@PostMapping(BUY_PGP_CREDIT_CARD_PAY_SUCCESS)
	R buyPgpCreditCardPaySuccess(@RequestBody LineRechargeRecord lineRechargeRecord);

	@PostMapping(GET_LINE_RECHARGE_RECORD_LIST)
	R getLineRechargeRecordList(@RequestParam long userId,@RequestParam int pageNo);

	@PostMapping(GET_LIST_BY_USERID)
	R<BigDecimal> getListByUserId(@RequestParam long userId,@RequestParam long rechargeId,@RequestParam long startTime,@RequestParam long endTime);
}
