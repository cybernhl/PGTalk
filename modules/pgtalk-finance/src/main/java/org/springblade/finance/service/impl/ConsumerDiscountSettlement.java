package org.springblade.finance.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.dto.SettlementInfo;
import org.springblade.coupon.enums.CouponStatus;
import org.springblade.coupon.feign.ICouponClient;
import org.springblade.coupon.vo.SettlementResult;
import org.springblade.finance.model.bo.PtActivityBO;
import org.springblade.finance.model.bo.PtActivityConfigBO;
import org.springblade.finance.service.BusinessPtActivityService;
import org.springblade.finance.service.ConsumerDiscountActivityService;
import org.springblade.finance.service.WalletHistoryService;
import org.springblade.finance.service.WalletService;
import org.springblade.common.utils.NumberUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.DiscountTransactionDTO;
import org.springblade.im.finance.entity.Wallet;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * 消費優惠結算
 *
 * @author Tyd
 * @date 2022/02/17 10:31
 */
@Slf4j
@Service
public class ConsumerDiscountSettlement {

	@Autowired
	private ICouponClient couponClient;
	@Autowired
	private WalletService walletService;
	@Autowired
	private WalletHistoryService walletHistoryService;
	@Autowired
	private BusinessPtActivityService businessPtActivityService;
	@Autowired
	private ConsumerDiscountActivityService consumerDiscountActivityService;

	public R<DiscountActivityPayBO> calculateDiscountDeduction(Long userId, Long businessId, BigDecimal money, Integer usePt, Integer bizType, String couponId) {
		SettlementResult settlement = null;
		if (Func.isNotBlank(couponId)) {
			R<SettlementResult> settlementResult = couponClient.computeCouponRule(new SettlementInfo()
				.setUserId(userId).setOrderMoney(money).setAssociate(businessId.toString()).setBizType(bizType).setCouponId(couponId)
			);
			if (!settlementResult.isSuccess()) {
				log.error("優惠券結算失敗===={}", settlementResult.getMsg());
				return R.fail(settlementResult.getMsg());
			}
			settlement = settlementResult.getData();
			if (Func.isBlank(settlement.getCouponId())) {
				log.error("用戶：{}, 優惠券折扣不滿足條件===={}", userId, couponId);
				return R.fail("優惠券折扣不滿足條件");
			}
			BigDecimal settlementMoney = settlement.getSettlementMoney();
			if (settlementMoney.compareTo(BigDecimal.ZERO) == 0) {
				DiscountActivityPayBO discountActivityPayBO = new DiscountActivityPayBO().setAmount(money)
					.setCouponId(settlement.getCouponId())
					.setCouponDiscountMoney(settlement.getCouponDiscountMoney())
					.setMerchantMoneyAfterCouponDiscount(settlementMoney)
					.setUserPayAfterCouponDiscount(settlementMoney)
					.setRealMoney(settlementMoney);
				log.info("優惠券折扣後====={}", Func.toJson(discountActivityPayBO));
				return R.data(discountActivityPayBO);
			}
		}
		ImUser user = PGTalkUserCache.getImUser(userId);
		boolean isRecommend;
		if (Objects.nonNull(user.getRecommandUserId()) && user.getRecommandUserId().equals(businessId)) {
			isRecommend = true;
		} else {
			isRecommend = false;
		}
		DiscountActivityPayBO discountActivityPayBO;
		if (Func.isNotEmpty(settlement)) {
			BigDecimal settlementMoney = settlement.getSettlementMoney();
			if (settlement.getIsUseWithOtherOffers()) {
				discountActivityPayBO = consumerDiscountActivityService.getDiscountBearMoney(user.getId(), businessId, settlementMoney, isRecommend);
				discountActivityPayBO
					.setAmount(money)
					.setCouponId(settlement.getCouponId())
					.setCouponDiscountMoney(settlement.getCouponDiscountMoney())
					.setMerchantMoneyAfterCouponDiscount(settlementMoney)
					.setUserPayAfterCouponDiscount(settlementMoney);
				log.info("優惠券折扣和商家折扣後====={}", Func.toJson(discountActivityPayBO));
			} else {
				discountActivityPayBO = new DiscountActivityPayBO()
					.setAmount(money)
					.setCouponId(settlement.getCouponId())
					.setUserPayAfterDiscount(settlementMoney)
					.setMerchantMoneyAfterDiscount(settlementMoney)
					.setCouponDiscountMoney(settlement.getCouponDiscountMoney())
					.setMerchantMoneyAfterCouponDiscount(settlementMoney)
					.setUserPayAfterCouponDiscount(settlementMoney);
				log.info("優惠券折扣後====={}", Func.toJson(discountActivityPayBO));
			}
		} else {
			discountActivityPayBO = consumerDiscountActivityService.getDiscountBearMoney(user.getId(), businessId, money, isRecommend);
			log.info("商家優惠折扣後====={}", Func.toJson(discountActivityPayBO));
		}
		// 用户折扣后支付金额
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		boolean isBusiness = false;
		Business business = PGTalkUserCache.getBusiness(businessId);
		if (Func.isNotEmpty(business)) {
			isBusiness = true;
		}
		PtActivityBO bo = checkPtActivity(user.getId(), userPayAfterDiscount, businessId, isBusiness, usePt);
		discountActivityPayBO
			.setPtDiscountId(bo.getPtDiscountId())
			.setRealMoney(bo.getRealMoney())
			.setPtDiscountMoney(bo.getPtDiscountMoney())
			.setPtCompanyBearMoney(bo.getPtCompanyBearMoney())
			.setPtMerchantBearMoney(bo.getPtMerchantBearMoney());
		log.info("最終優惠金額==={}", Func.toJson(discountActivityPayBO));
		return R.data(discountActivityPayBO);
	}

	public PtActivityBO checkPtActivity(long userId, BigDecimal userPayAfterDiscount, long businessId, boolean isBusiness, Integer usePt) {
		PtActivityBO bo = new PtActivityBO()
			.setRealMoney(userPayAfterDiscount);
		if (usePt == null || usePt == 0) {
			log.info("用户没有选择PT支付, {}", usePt);
			return bo;
		}
		if (!isBusiness) {
			log.error("不是商家: {}", businessId);
			return bo;
		}
		PtActivityConfigBO businessPtActivity = businessPtActivityService.getLatestBusinessPtActivityList(businessId);
		if (Func.isEmpty(businessPtActivity) || IsEnable.notEnabled.getCode() == businessPtActivity.getStatus()) {
			log.info("当前没有启用的活动");
			return bo;
		}

		BigDecimal realMoney = userPayAfterDiscount;
		BigDecimal ptDiscountMoney = BigDecimal.ZERO;
		BigDecimal ptMerchantBearMoney = BigDecimal.ZERO;
		BigDecimal ptCompanyBearMoney = BigDecimal.ZERO;
		// 折扣比例
		Integer ptProportion = businessPtActivity.getPtProportion();
		Long activityId = 0L;
		Wallet wallet = walletService.getWallet(userId);
		if (wallet.getPtMoney().compareTo(BigDecimal.ZERO) > 0 && ptProportion > 0) {
			activityId = businessPtActivity.getActivityId();
			// 用户折扣PT金额
			ptDiscountMoney = NumberUtils.multiply(userPayAfterDiscount, ptProportion, 2);
			BigDecimal upPayPtMoney = NumberUtils.roundingUp(ptDiscountMoney); // 向上取整
			if (wallet.getPtMoney().compareTo(upPayPtMoney) < 0) { // 余额小于向上取整的金额
				ptDiscountMoney = NumberUtils.roundingDown(wallet.getPtMoney()); // 用户余额向下取整
			} else {
				ptDiscountMoney = upPayPtMoney;
			}
			// 用户PGP金额
			realMoney = userPayAfterDiscount.subtract(ptDiscountMoney);
			// 商家承担金额
			Integer businessProportion = businessPtActivity.getBusinessProportion();
			if (businessProportion > 0) {
				ptMerchantBearMoney = NumberUtils.multiply(ptDiscountMoney, businessProportion, 2);
				ptMerchantBearMoney = NumberUtils.roundingUp(ptMerchantBearMoney); //  无条件进位
			}
			// 平台承担金额
			ptCompanyBearMoney = ptDiscountMoney.subtract(ptMerchantBearMoney);
		}
		return new PtActivityBO()
			.setPtDiscountId(activityId)
			.setRealMoney(realMoney)
			.setPtDiscountMoney(ptDiscountMoney)
			.setPtMerchantBearMoney(ptMerchantBearMoney)
			.setPtCompanyBearMoney(ptCompanyBearMoney);
	}

	private void buildTransactionFlow(Long userId, Long destId, BigDecimal amount, String content, String recordId, Integer moneyDirect, Integer walletType, Integer moneyType, String remark) {
		int updateWallet = walletService.updateWallet(userId, amount, moneyDirect, WalletAccountEnum.getEnumByCode(walletType));
		if (updateWallet > 0) {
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
			walletHistoryService.save(walletHistory);
		} else {
			log.error("用户:{}執行交易操作失败: {}", userId, moneyDirect);
			throw new ServiceException("交易失敗");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	public void discountTransaction(DiscountTransactionDTO transactionDTO) {
		Long userId = transactionDTO.getUserId();
		Long destId = transactionDTO.getDestId();
		String content = transactionDTO.getContent();
		String recordId = transactionDTO.getRecordId();
		// 訂單金額
		BigDecimal amount = transactionDTO.getAmount();
		// 實際支付金額
		BigDecimal realMoney = transactionDTO.getRealMoney();

		// 信用卡支付時不需扣款
		if (!transactionDTO.getIsCreditCard()) {
			// 來源流水
			int fromWalletType = transactionDTO.getFromWalletType();
			Integer fromMoneyType = transactionDTO.getFromMoneyType();
			buildTransactionFlow(userId, destId, realMoney, content, recordId, -1, fromWalletType, fromMoneyType, content);
		}

		// 目標流水
		int destWalletType = transactionDTO.getDestWalletType();
		Integer destMoneyType = transactionDTO.getDestMoneyType();
		buildTransactionFlow(destId, userId, realMoney, content, recordId, 1, destWalletType, destMoneyType, content);

		BigDecimal ptDiscountMoney = transactionDTO.getPtDiscountMoney();
		if (ptDiscountMoney.compareTo(BigDecimal.ZERO) > 0) {
			buildTransactionFlow(userId, destId, ptDiscountMoney, content, recordId, -1, WalletAccountEnum.PT账户.getCode(), transactionDTO.getPtMoneyType(), content);
		}

		BigDecimal discountMoney = transactionDTO.getDiscountMoney();
		BigDecimal companyBearMoney = transactionDTO.getCompanyBearMoney();
		if (companyBearMoney.compareTo(BigDecimal.ZERO) > 0) {
			String remark = String.format("訂單金額: %s, 折扣金額: %s", MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(discountMoney));
			buildTransactionFlow(destId, userId, companyBearMoney, MoneyTypeEnum.公司承担折扣金额.getValue(), recordId, 1, WalletAccountEnum.商家账户.getCode(), MoneyTypeEnum.公司承担折扣金额.getCode(), remark);
		}

		BigDecimal ptCompanyBearMoney = transactionDTO.getPtCompanyBearMoney();
		BigDecimal userPayAfterDiscount = transactionDTO.getUserPayAfterDiscount();
		if (ptCompanyBearMoney.compareTo(BigDecimal.ZERO) > 0) {
			String fromRemark = String.format("訂單金額: %s, 折扣活動後訂單金額: %s, PT折扣金額: %s",MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(userPayAfterDiscount), MoneyFormatUtils.toString(ptDiscountMoney));
			buildTransactionFlow(destId, userId, ptCompanyBearMoney, MoneyTypeEnum.PT公司承擔金額.getValue(), recordId, 1, WalletAccountEnum.商家账户.getCode(), MoneyTypeEnum.PT公司承擔金額.getCode(), fromRemark);
		}
		if (Func.isNotBlank(transactionDTO.getCouponId())) {
			couponClient.updateUserCouponStatus(userId, transactionDTO.getCouponId(), CouponStatus.USED.getCode(), transactionDTO.getOrderType(), recordId);
		}
	}
}
