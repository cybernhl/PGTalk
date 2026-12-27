package org.springblade.finance.feign;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.service.*;
import org.springblade.finance.service.impl.ConsumerDiscountSettlement;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.DiscountDealsTransactionDTO;
import org.springblade.im.finance.dto.DiscountTransactionDTO;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.entity.RechargeRecord;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.enums.WithdrawType;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;
import java.util.List;

/**
 * 资金
 *
 * @author Tyd
 * @date 2021/06/09 15:26
 */
@Slf4j
@ApiIgnore()
@RestController
@AllArgsConstructor
public class FinanceClient implements IFinanceClient {

	@Autowired
	private WalletService walletService;

	@Autowired
	private WalletHistoryService walletHistoryService;

	@Autowired
	private ConsumerDiscountActivityService consumerDiscountActivityService;

	@Autowired
	private RechargeRecordService rechargeRecordService;

	@Autowired
	private IDiamondPurchaseRecordService diamondPurchaseRecordService;

	@Autowired
	private TransformService transformService;

	@Autowired
	private ElectronInvoiceService electronInvoiceService;

	@Autowired
	private ConsumerDiscountSettlement consumerDiscountSettlement;

	@Override
	public R<BigDecimal> sumWalletHistory(Long userId, Integer walletType) {
		return R.data(walletHistoryService.sumWalletHistory(userId, walletType));
	}

	@Override
	public R<BigDecimal> getBalance(Long userId) {
		return R.data(walletService.getBalance(userId));
	}

	@Override
	public R<BigDecimal> getBalance(Long userId, WalletAccountEnum type) {
		return R.data(walletService.getBalance(userId, type));
	}

	@Override
	public R<Integer> updateWallet(Long userId, BigDecimal amount, Integer moneyDirect, WalletAccountEnum type) {
		return R.data(walletService.updateWallet(userId, amount, moneyDirect, type));
	}

	@Override
	public R<Boolean> validateBalance(Long userId, BigDecimal amount) {
		return R.data(walletService.validateBalance(userId, amount));
	}

	@Override
	public R<Boolean> validateBalance(Long userId, BigDecimal amount, WalletAccountEnum type) {
		return R.data(walletService.validateBalance(userId, amount, type));
	}

	@Override
	public R<BigDecimal> sumConsumptionMoneyByMonth(Long userId) {
		return R.data(walletHistoryService.sumConsumptionMoneyByMonth(userId));
	}

	@Override
	public R<BigDecimal> sumConsumptionMoney(List<Long> userIds, Long startTime, Long endTime) {
		return R.data(walletHistoryService.sumConsumptionMoney(userIds, startTime, endTime));
	}

	@Override
	public R<BigDecimal> getDiscountMoney(Long userId, Long merchantId, BigDecimal amount, Boolean isRecommend) {
		return R.data(consumerDiscountActivityService.getDiscountMoney(userId, merchantId, amount, isRecommend));
	}

	@Override
	public R transaction(TransactionDTO transactionDTO) {
		Long userId = transactionDTO.getUserId();
		Long destId = transactionDTO.getDestId();
		String content = transactionDTO.getContent();
		String recordId = transactionDTO.getRecordId();
		BigDecimal amount = transactionDTO.getAmount();
		BigDecimal destAmount = transactionDTO.getDestAmount();
		String remark = transactionDTO.getRemark();
		if (Func.isEmpty(destAmount)) {
			destAmount = amount;
		}
		if (Func.isBlank(remark)) {
			remark = content;
		}
		Integer fromMoneyDirect = transactionDTO.getFromMoneyDirect();
		int fromWalletType = transactionDTO.getFromWalletType();
		Integer fromMoneyType = transactionDTO.getFromMoneyType();
		R from = singleTransaction(userId, destId, amount, content, remark, recordId, fromMoneyDirect, fromWalletType, fromMoneyType);
		if (!from.isSuccess()) {
			throw new ServiceException("from余额交易失败");
		}
		if (fromWalletType == WalletAccountEnum.钻石账户.getCode()) {
			boolean success = diamondPurchaseRecordService.saveConsumeRecords(userId,amount.intValue(),fromMoneyType, content);
			if (!success) {
				log.error("消费记录保存失败");
			}
		}
		Integer destMoneyDirect = transactionDTO.getDestMoneyDirect();
		Integer destMoneyType = transactionDTO.getDestMoneyType();
		int destWalletType = transactionDTO.getDestWalletType();
		R to = singleTransaction(destId, userId, destAmount, content, remark, recordId, destMoneyDirect, destWalletType, destMoneyType);
		if (!to.isSuccess()) {
			throw new ServiceException("to余额交易失败");
		}
		return R.status(from.isSuccess() && to.isSuccess());
	}

	@Override
	public R discountTransaction(DiscountTransactionDTO transactionDTO) {
		consumerDiscountSettlement.discountTransaction(transactionDTO);
		return R.status(true);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Long> singleTransaction(Long userId, Long destId, BigDecimal amount, String content, String recordId, Integer moneyDirect, Integer walletType, Integer moneyType) {
		int updateWallet = walletService.updateWallet(userId, amount, moneyDirect, WalletAccountEnum.getEnumByCode(walletType));
		boolean flag = updateWallet > 0;
		if (flag) {
			WalletHistory walletHistory = new WalletHistory();
			walletHistory.setAmount(amount);
			walletHistory.setUserId(userId);
			walletHistory.setDestId(destId);
			walletHistory.setMoneyDirect(moneyDirect);
			walletHistory.setDestType(1);
			walletHistory.setMoneyType(moneyType);
			walletHistory.setOccurTime(System.currentTimeMillis());
			walletHistory.setContent(content);
			walletHistory.setRemark(content);
			walletHistory.setExtendData(recordId);
			walletHistory.setWalletType(walletType);
			flag = walletHistoryService.save(walletHistory);
			if (!flag) {
				log.error("用户:{} Save WalletHistory操作失败: {}", userId,moneyDirect);
				throw new ServiceException("流水写入失败");
			}
			if (WalletAccountEnum.钻石账户.getCode().equals(walletType) && MoneyTypeEnum.isSaveDiamondRecord(moneyType)) {
				diamondPurchaseRecordService.saveActivityRecords(userId, recordId, amount, walletHistory.getId(), choosePayModel(moneyType), content, content);
			}
			return R.data(walletHistory.getId());
		} else {
			log.error("用户:{} singleTransaction操作失败: {}", userId,moneyDirect);
		}
		return R.fail("资金操作失败");
	}

	public Integer choosePayModel(Integer moneyType) {
		MoneyTypeEnum code = MoneyTypeEnum.getEnumByCode(moneyType);
		switch (code) {
			case 遊戲贈送:
				return 8;
			case 獎金池回饋:
				return 9;
			case 鑽石活動紅包:
				return 10;
			default:
				return 7;
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Long> singleTransaction(Long userId, Long destId, BigDecimal amount, String content, String remark, String recordId, Integer moneyDirect, Integer walletType, Integer moneyType) {
		int updateWallet = walletService.updateWallet(userId, amount, moneyDirect, WalletAccountEnum.getEnumByCode(walletType));
		boolean flag = updateWallet > 0;
		if (flag) {
			WalletHistory walletHistory = new WalletHistory();
			walletHistory.setAmount(amount);
			walletHistory.setUserId(userId);
			walletHistory.setDestId(destId);
			walletHistory.setMoneyDirect(moneyDirect);
			walletHistory.setDestType(1);
			walletHistory.setMoneyType(moneyType);
			walletHistory.setOccurTime(System.currentTimeMillis());
			walletHistory.setContent(content);
			walletHistory.setRemark(remark);
			walletHistory.setExtendData(recordId);
			walletHistory.setWalletType(walletType);
			flag = walletHistoryService.save(walletHistory);
			if (!flag) {
				log.error("用户:{} Save WalletHistory操作失败: {}", userId,moneyDirect);
				throw new ServiceException("流水写入失败");
			}
			if (WalletAccountEnum.钻石账户.getCode().equals(walletType) && MoneyTypeEnum.isSaveDiamondRecord(moneyType)) {
				diamondPurchaseRecordService.saveActivityRecords(userId, recordId, amount, walletHistory.getId(), choosePayModel(moneyType), content, remark);
			}
			return R.data(walletHistory.getId());
		} else {
			log.error("用户:{} singleTransaction操作失败: {}", userId,moneyDirect);
		}
		return R.fail("资金操作失败");
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R paidJoinGroup(Long userId, Long destId, Long groupId, BigDecimal amount) {

		// 更新wallet
		walletService.updateWallet(userId, amount, -1,WalletAccountEnum.普通账户);

		// 保存到交易记录
		WalletHistory walletHis = new WalletHistory();
		walletHis.setAmount(amount);
		walletHis.setDestId(groupId);
		walletHis.setDestType(IMConstants.MSG_FROM_SYS);
		walletHis.setMoneyDirect(-1);
		walletHis.setMoneyType(MoneyTypeEnum.付费加群.getCode());
		walletHis.setOccurTime(System.currentTimeMillis());
		walletHis.setUserId(userId);
		walletHis.setContent("付费加群");
		walletHis.setRemark("付费加群");
		walletHistoryService.save(walletHis);

		// 更新wallet
		walletService.updateWallet(destId, amount, 1,WalletAccountEnum.普通账户);

		// 保存到交易记录
		WalletHistory walletOwnHis = new WalletHistory();
		walletOwnHis.setAmount(amount);
		walletOwnHis.setDestId(groupId);
		walletOwnHis.setDestType(IMConstants.MSG_FROM_SYS);
		walletOwnHis.setMoneyDirect(1);
		walletOwnHis.setMoneyType(MoneyTypeEnum.付费加群.getCode());
		walletOwnHis.setOccurTime(System.currentTimeMillis());
		walletOwnHis.setUserId(destId);
		walletOwnHis.setContent("付费加群");
		walletOwnHis.setRemark("付费加群");
		walletHistoryService.save(walletOwnHis);

		return R.status(true);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R rechargeTransaction(RechargeRecord rechargeRecord) {
		Long userId = rechargeRecord.getUserId();
		BigDecimal amount = rechargeRecord.getAmount();
		int row = walletService.updateWallet(userId, amount, 1,WalletAccountEnum.普通账户);
		boolean flag = row > 0;
		if (flag) {
			// 保存到交易记录
			WalletHistory history = new WalletHistory();
			history.setAmount(amount);
			history.setDestId(userId);
			history.setMoneyDirect(1);
			history.setDestType(1);
			history.setMoneyType(MoneyTypeEnum.CZ.getCode());
			history.setOccurTime(System.currentTimeMillis());
			history.setUserId(userId);
			history.setContent(rechargeRecord.getRemark());
			history.setRemark(rechargeRecord.getRemark());
			walletHistoryService.save(history);

			rechargeRecord.setDestId(history.getId());
			rechargeRecordService.save(rechargeRecord);
		}
		return R.status(flag);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R voiceChatTransaction(Long userId, Long destId, BigDecimal balance, BigDecimal consumeMoney, String content, String recordId, Integer chatType) {
		int updateWallet = walletService.updateWallet(userId, balance, 1,WalletAccountEnum.钻石账户);
		boolean flag = updateWallet > 0;
		if (!flag) {
			throw new ServiceException("声聊用户支出交易失败");
		}
		if (consumeMoney.compareTo(BigDecimal.ZERO) > 0) {
			WalletHistory userExpenditure = new WalletHistory();
			userExpenditure.setAmount(consumeMoney);
			userExpenditure.setUserId(userId);
			userExpenditure.setDestId(destId);
			userExpenditure.setMoneyDirect(-1);
			userExpenditure.setDestType(1);
			userExpenditure.setMoneyType(MoneyTypeEnum.声聊用户支出.getCode());
			userExpenditure.setOccurTime(System.currentTimeMillis());
			userExpenditure.setContent(content);
			userExpenditure.setRemark(content);
			userExpenditure.setExtendData(recordId);
			userExpenditure.setWalletType(WalletAccountEnum.钻石账户.getCode());
			boolean save = walletHistoryService.save(userExpenditure);
			if (!save) {
				throw new ServiceException("声聊用户支出交易流水失败");
			}
			diamondPurchaseRecordService.saveConsumeRecords(userId,consumeMoney.intValue(),MoneyTypeEnum.声聊用户支出.getCode(), content);

			updateWallet = walletService.updateWallet(destId, consumeMoney, 1, WalletAccountEnum.声聊账户);
			if (updateWallet == 0) {
				throw new ServiceException("声聊主播收入交易失败");
			}

			WalletHistory walletHistory = new WalletHistory();
			walletHistory.setAmount(consumeMoney);
			walletHistory.setUserId(destId);
			walletHistory.setDestId(userId);
			walletHistory.setMoneyDirect(1);
			walletHistory.setDestType(1);
			walletHistory.setMoneyType(MoneyTypeEnum.声聊主播收入.getCode());
			walletHistory.setOccurTime(System.currentTimeMillis());
			walletHistory.setContent(content);
			walletHistory.setRemark(content);
			walletHistory.setExtendData(recordId);
			walletHistory.setWalletType(WalletAccountEnum.声聊账户.getCode());
			save = walletHistoryService.save(walletHistory);
			if (!save) {
				throw new ServiceException("声聊主播收入交易流水失败");
			}
		}
		return R.status(flag);
	}

	@Override
	public R<Long> liveWithdrawTransaction(Long userId, String nickName, WithdrawType withdrawType, BigDecimal amount, BigDecimal fee, BigDecimal realAmount, Boolean isBusiness) {
		Integer fromWalletType, destWalletType, fromMoneyType, destMoneyType;
		if (withdrawType.value == WithdrawType.VOICE.value) {
			fromWalletType = WalletAccountEnum.声聊账户.getCode();
			fromMoneyType = MoneyTypeEnum.声聊提現到PGP賬戶支出.getCode();
			destMoneyType = MoneyTypeEnum.声聊提現到PGP賬戶.getCode();
		} else {
			fromWalletType = WalletAccountEnum.直播账户.getCode();
			fromMoneyType = MoneyTypeEnum.直播提現到PGP賬戶支出.getCode();
			destMoneyType = MoneyTypeEnum.直播提現到PGP賬戶.getCode();
		}
		if (isBusiness) {
			destWalletType = WalletAccountEnum.商家账户.getCode();
		} else {
			destWalletType = WalletAccountEnum.普通账户.getCode();
		}
		String content = String.format("%s提現: %s", withdrawType.name, amount);
		R from = singleTransaction(userId, userId, amount, content, "", -1, fromWalletType, fromMoneyType);
		if (!from.isSuccess()) {
			throw new ServiceException("提现失败");
		}
		content = String.format("%s提現: %s, 實際到賬：%s", withdrawType.name, amount, realAmount);
		R to = singleTransaction(userId, userId, realAmount, content, "", 1, destWalletType, destMoneyType);
		if (!to.isSuccess()) {
			throw new ServiceException("提现失败");
		}
		processingHandlingFee(userId, nickName, amount, fee, withdrawType);
		return to;
	}

	@Transactional(rollbackFor = Exception.class)
	public void processingHandlingFee(long userId, String nickName, BigDecimal amount, BigDecimal fee, WithdrawType withdrawType) {
		if (BigDecimal.ZERO.compareTo(fee) >= 0) {
			return;
		}
		String sysConfigValue = "";
		if (withdrawType == WithdrawType.LIVE) {
			sysConfigValue = ParamCache.getValue(SysConfigEnum.直播手续费收益账号.getCode());
		} else if (withdrawType == WithdrawType.VOICE) {
			sysConfigValue = ParamCache.getValue(SysConfigEnum.声聊手续费收益账号.getCode());
		}
		if (StringUtils.isBlank(sysConfigValue)) {
			return;
		}
		long commissionAccount = Long.parseLong(sysConfigValue);
		int update = walletService.updateWallet(commissionAccount, fee, 1, WalletAccountEnum.商家账户);
		if (update > 0) {
			WalletHistory history = new WalletHistory();
			history.setDestId(userId);
			history.setDestType(1);
			history.setOccurTime(System.currentTimeMillis());
			history.setUserId(commissionAccount);
			history.setAmount(fee);
			if (withdrawType == WithdrawType.LIVE) {
				history.setMoneyType(MoneyTypeEnum.直播手续费收入.getCode());
			} else if (withdrawType == WithdrawType.VOICE) {
				history.setMoneyType(MoneyTypeEnum.声聊手续费收入.getCode());
			}
			history.setMoneyDirect(1);
			history.setWalletType(WalletAccountEnum.商家账户.getCode());
			history.setContent(String.format("播主:%s(%s)%s提現: %s, 所得手續費：%s", nickName, userId, withdrawType.name, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(fee)));
			history.setRemark(String.format("播主:%s(%s)%s提現: %s, 所得手續費：%s", nickName, userId, withdrawType.name, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(fee)));
			walletHistoryService.save(history);
		}
	}

	@Override
	public R<Long> diamondWithdrawTransaction(Long userId, Integer withdrawType, BigDecimal amount, BigDecimal realAmount) {
		WalletAccountEnum walletAccount;
		MoneyTypeEnum fromMoneyType;
		MoneyTypeEnum destMoneyType;
		String fromContent, destContent;
		if (WithdrawType.LIVE.value == withdrawType) {
			walletAccount = WalletAccountEnum.直播钻石账户;
			fromMoneyType = MoneyTypeEnum.直播钻石提现支出;
			destMoneyType = MoneyTypeEnum.直播钻石提现收入;
			fromContent = "直播鑽石提現：" + MoneyFormatUtils.toString(amount);
			destContent = String.format("直播鑽石提現：%s, 實際到賬PGP：%s", MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(realAmount));
		} else {
			walletAccount = WalletAccountEnum.声聊账户;
			fromMoneyType = MoneyTypeEnum.声聊钻石提现支出;
			destMoneyType = MoneyTypeEnum.声聊钻石提现收入;
			//fromContent = "聲聊鑽石提現：" + MoneyFormatUtils.toString(amount);
			fromContent = "語音收益提現到PGP賬戶";
			destContent = String.format("語音收益提現：%s, 實際到賬PGP：%s", MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(realAmount));
		}
		R from = singleTransaction(userId, userId, amount, fromContent, "", -1, walletAccount.getCode(), fromMoneyType.getCode());
		if (!from.isSuccess()) {
			throw new ServiceException("提现失败");
		}
		R to = singleTransaction(userId, userId, realAmount, destContent, "", 1, WalletAccountEnum.普通账户.getCode(), destMoneyType.getCode());
		if (!to.isSuccess()) {
			throw new ServiceException("提现失败");
		}
		return to;
	}

	@Override
	public R<DiscountActivityPayBO> calculateCouponDiscountDeduction(Long userId, Long businessId, BigDecimal money, Integer usePt, Integer bizType, String couponId) {
		return consumerDiscountSettlement.calculateDiscountDeduction(userId, businessId, money, usePt, bizType, couponId);
	}

	@Override
	public R deliveryDiscountDealsTransaction(DiscountDealsTransactionDTO dto) {
		return transformService.discountDeals(dto);
	}

	@Override
	public R createInvoice(Long userId, String transactionId, Integer bizType, BigDecimal amount) {
		Result createInvoice = electronInvoiceService.createInvoice(userId, transactionId, bizType, amount);
		return R.status(createInvoice.isSuccess());
	}

	@Override
	public R cleanBalance(Long userId) {
	    walletService.cleanBalance(userId);
		return R.status(true);
	}

	@Override
	public R<List<Long>> getAllParticipant(String ids) {
		return R.data(consumerDiscountActivityService.getAllParticipant(ids));
	}

	@Override
	public R bonusPoolTransaction(TransactionDTO transactionDTO) {
		Long userId = transactionDTO.getUserId();
		Long destId = transactionDTO.getDestId();
		String content = transactionDTO.getContent();
		String recordId = transactionDTO.getRecordId();
		BigDecimal amount = transactionDTO.getAmount();
		BigDecimal destAmount = transactionDTO.getDestAmount();
		String remark = transactionDTO.getRemark();
		if (Func.isEmpty(destAmount)) {
			destAmount = amount;
		}
		Integer fromMoneyDirect = transactionDTO.getFromMoneyDirect();
		int fromWalletType = transactionDTO.getFromWalletType();
		Integer fromMoneyType = transactionDTO.getFromMoneyType();
		R from = singleTransaction(userId, destId, amount, content, content, recordId, fromMoneyDirect, fromWalletType, fromMoneyType);
		if (!from.isSuccess()) {
			throw new ServiceException("from余额交易失败");
		}
		if (fromWalletType == WalletAccountEnum.钻石账户.getCode()) {
			boolean success = diamondPurchaseRecordService.saveConsumeRecords(userId,amount.intValue(),fromMoneyType, content);
			if (!success) {
				log.error("消费记录保存失败");
			}
		}
		Integer destMoneyDirect = transactionDTO.getDestMoneyDirect();
		Integer destMoneyType = transactionDTO.getDestMoneyType();
		int destWalletType = transactionDTO.getDestWalletType();
		// 若是獎金池回饋
		if (MoneyTypeEnum.獎金池回饋.getCode().equals(destMoneyType) && destAmount.compareTo(BigDecimal.ZERO) == 0) {
			return R.status(from.isSuccess());
		}
		R to = singleTransaction(destId, userId, destAmount, remark, remark, recordId, destMoneyDirect, destWalletType, destMoneyType);
		if (!to.isSuccess()) {
			throw new ServiceException("to余额交易失败");
		}
		return R.status(from.isSuccess() && to.isSuccess());
	}
}
