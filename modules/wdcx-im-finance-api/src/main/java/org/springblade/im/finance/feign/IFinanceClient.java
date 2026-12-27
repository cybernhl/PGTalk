package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.DiscountDealsTransactionDTO;
import org.springblade.im.finance.dto.DiscountTransactionDTO;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.entity.RechargeRecord;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.enums.WithdrawType;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_FINANCE_NAME
)
public interface IFinanceClient {

	String API_PREFIX = "/client";
	String UPDATE_WALLET_BY_TYPE = API_PREFIX + "/update-wallet-by-type";
	String GET_BALANCE = API_PREFIX + "/get-balance";
	String GET_BALANCE_BY_TYPE = API_PREFIX + "/get-balance-by-type";
	String VALIDATE_BALANCE = API_PREFIX + "/validate_balance";
	String VALIDATE_BALANCE_BY_TYPE = API_PREFIX + "/validate-balance-by-type";
	String SUM_CONSUMPTION_MONEY_BY_MONTH = API_PREFIX + "/sum-consumption-money-by-month";
	String SUM_CONSUMPTION_MONEY = API_PREFIX + "/sum-consumption-money";
	String GET_DISCOUNT_MONEY = API_PREFIX + "/get-discount-money";
	String TRANSACTION = API_PREFIX + "/transaction";
	String SINGLE_TRANSACTION = API_PREFIX + "/single-transaction";
	String PAID_JOIN_GROUP = API_PREFIX + "/paid-join-group";
	String RECHARGE_TRANSACTION = API_PREFIX + "/recharge-transaction";
	String VOICE_CHAT_TRANSACTION = API_PREFIX + "/voice-chat-transaction";
	String LIVE_WITHDRAW_TRANSACTION = API_PREFIX + "/live-withdraw-transaction";
	String SUM_WALLET_HISTORY = API_PREFIX + "/sum-wallet-history";
	String DIAMOND_WITHDRAW_TRANSACTION = API_PREFIX + "/diamondWithdrawTransaction";
	String SINGLE_TRANSACTION_NEW = API_PREFIX + "/single-transaction-new";
	String DELIVERY_DISCOUNT_DEALS_TRANSACTION = API_PREFIX + "/delivery-discount-deals-transaction";
	String CREATE_INVOICE = API_PREFIX + "/create-invoice";
	String DISCOUNT_TRANSACTION = API_PREFIX + "/discount-transaction";
	String CALCULATE_COUPON_DISCOUNT_DEDUCTION = API_PREFIX + "/calculate-coupon-discount-deduction";
	String CLEAN_BALANCE = API_PREFIX + "/clean-balance";
	String GET_CONSUMER_DISCOUNT_BUSINESS_LIST = API_PREFIX + "/get-consumer-discount-business-list";
	String GET_ALL_PARTICIPANT = API_PREFIX + "/get-all-participant";
	String BONUS_POOL_TRANSACTION = API_PREFIX + "/bonus-pool-transaction";

	@PostMapping(SUM_WALLET_HISTORY)
	R<BigDecimal> sumWalletHistory(@RequestParam Long userId, @RequestParam Integer walletType);

	@PostMapping(GET_BALANCE)
	R<BigDecimal> getBalance(@RequestParam Long userId);

	// TODO 接口
	@PostMapping(GET_BALANCE_BY_TYPE)
	R<BigDecimal> getBalance(@RequestParam Long userId, @RequestParam WalletAccountEnum type);

	@PostMapping(UPDATE_WALLET_BY_TYPE)
	R<Integer> updateWallet(@RequestParam Long userId, @RequestParam BigDecimal amount, @RequestParam Integer moneyDirect, @RequestParam WalletAccountEnum type);

	@PostMapping(VALIDATE_BALANCE)
	R<Boolean> validateBalance(@RequestParam Long userId, @RequestParam BigDecimal amount);

	@PostMapping(VALIDATE_BALANCE_BY_TYPE)
	R<Boolean> validateBalance(@RequestParam Long userId, @RequestParam BigDecimal amount, @RequestParam WalletAccountEnum type);

	@PostMapping(SUM_CONSUMPTION_MONEY_BY_MONTH)
	R<BigDecimal> sumConsumptionMoneyByMonth(@RequestParam Long userId);

	@PostMapping(SUM_CONSUMPTION_MONEY)
	R<BigDecimal> sumConsumptionMoney(@RequestBody List<Long> userIds, @RequestParam Long startTime, @RequestParam Long endTime);

	@PostMapping(GET_DISCOUNT_MONEY)
    R<BigDecimal> getDiscountMoney(@RequestParam Long userId, @RequestParam Long merchantId, @RequestParam BigDecimal amount, @RequestParam Boolean isRecommend);

	// TODO 接口
	@PostMapping(TRANSACTION)
	R transaction(@RequestBody TransactionDTO transactionDTO);

	@PostMapping(DISCOUNT_TRANSACTION)
	R discountTransaction(@RequestBody DiscountTransactionDTO transactionDTO);

	@PostMapping(SINGLE_TRANSACTION)
	R<Long> singleTransaction(@RequestParam Long userId, @RequestParam Long destId, @RequestParam BigDecimal amount, @RequestParam(required = false) String content, @RequestParam(required = false) String recordId, @RequestParam Integer moneyDirect, @RequestParam Integer walletType, @RequestParam Integer moneyType);

	// TODO 接口
	@PostMapping(SINGLE_TRANSACTION_NEW)
	R<Long> singleTransaction(@RequestParam Long userId, @RequestParam Long destId, @RequestParam BigDecimal amount, @RequestParam(required = false) String content, @RequestParam(required = false) String remark, @RequestParam(required = false) String recordId, @RequestParam Integer moneyDirect, @RequestParam Integer walletType, @RequestParam Integer moneyType);

	@PostMapping(PAID_JOIN_GROUP)
	R paidJoinGroup(@RequestParam Long userId, @RequestParam Long destId, @RequestParam Long groupId, @RequestParam BigDecimal amount);

	@PostMapping(RECHARGE_TRANSACTION)
	R rechargeTransaction(@RequestBody RechargeRecord rechargeRecord);

	@PostMapping(VOICE_CHAT_TRANSACTION)
	R voiceChatTransaction(@RequestParam Long userId, @RequestParam Long destId, @RequestParam BigDecimal balance, @RequestParam BigDecimal consumeMoney, @RequestParam String content, @RequestParam String recordId, Integer chatType);

	@PostMapping(LIVE_WITHDRAW_TRANSACTION)
	R<Long> liveWithdrawTransaction(@RequestParam Long userId, @RequestParam String nickName, @RequestParam WithdrawType withdrawType, @RequestParam BigDecimal amount, @RequestParam BigDecimal fee, @RequestParam BigDecimal realAmount, @RequestParam Boolean isBusiness);

	@PostMapping(DIAMOND_WITHDRAW_TRANSACTION)
	R<Long> diamondWithdrawTransaction(@RequestParam Long userId, @RequestParam Integer withdrawType, @RequestParam BigDecimal amount, @RequestParam BigDecimal realAmount);

	@PostMapping(CALCULATE_COUPON_DISCOUNT_DEDUCTION)
	R<DiscountActivityPayBO> calculateCouponDiscountDeduction(@RequestParam Long userId, @RequestParam Long businessId, @RequestParam BigDecimal money, @RequestParam Integer usePt,  @RequestParam Integer bizType,  @RequestParam(required = false) String couponId);

	@PostMapping(DELIVERY_DISCOUNT_DEALS_TRANSACTION)
	R deliveryDiscountDealsTransaction(@RequestBody DiscountDealsTransactionDTO dto);

	@PostMapping(CREATE_INVOICE)
	R createInvoice(@RequestParam Long userId, @RequestParam String transactionId, @RequestParam Integer bizType, @RequestParam BigDecimal amount);

	@PostMapping(CLEAN_BALANCE)
	R cleanBalance(@RequestParam Long userId);

	@PostMapping(GET_ALL_PARTICIPANT)
	R<List<Long>> getAllParticipant(@RequestParam(required = false) String ids);

	@PostMapping(BONUS_POOL_TRANSACTION)
	R bonusPoolTransaction(@RequestBody TransactionDTO transactionDTO);
}
