package org.springblade.finance.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.enums.CouponStatus;
import org.springblade.coupon.feign.ICouponClient;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.enums.CreditCardType;
import org.springblade.creditcard.feign.ICreditCardApiClient;
import org.springblade.finance.model.dto.ConsumptionRefundDTO;
import org.springblade.finance.sender.FanoutSender;
import org.springblade.finance.service.*;
import org.springblade.finance.utils.MessageFactory;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.entity.ConsumerPresentationRecordActivity;
import org.springblade.im.finance.entity.ConsumerRefundRecord;
import org.springblade.im.finance.entity.ConsumerTransferRecord;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.OrderStatus;
import org.springblade.im.finance.enums.RefundStatus;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.vo.ConsumerTransferRecordVO;
import org.springblade.im.mapper.ConsumerTransferRecordMapper;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 消费转账记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-29
 */
@Service
public class ConsumerTransferRecordServiceImpl extends ServiceImpl<ConsumerTransferRecordMapper, ConsumerTransferRecord> implements ConsumerTransferRecordService {

    @Autowired
    private WalletService walletService;
    @Autowired
    private WalletHistoryService walletHistoryService;
    @Autowired
    private IAppUserClient appUserClient;
    @Autowired
    private ConsumerRefundRecordService consumerRefundRecordService;
    @Autowired
    private MessageFactory msgFactory;
    @Autowired
    private ProducerManger producerManger;
	@Autowired
	private ICreditCardApiClient creditCardApiClient;
	@Autowired
	private ElectronInvoiceService electronInvoiceService;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private FanoutSender fanoutSender;
	@Autowired
	private ICouponClient couponClient;

    @Override
    public Long getConsumerTransfer(Long userId, Long destId, LocalDateTime startTime, LocalDateTime endTime) {
        Long count = baseMapper.selectConsumerTransfer(userId, destId, startTime, endTime);
        return count != null ? count: 0;
    }

    @Override
    public Long saveConsumerTransferRecord(Long userId, Long destId, BigDecimal amount, BigDecimal discount, BigDecimal realMoney, String associateId, Integer payType) {
        ConsumerTransferRecord consumerTransferRecord = new ConsumerTransferRecord();
        consumerTransferRecord.setUserId(userId);
        consumerTransferRecord.setDestId(destId);
        consumerTransferRecord.setAmount(amount);
        consumerTransferRecord.setDiscount(discount);
        consumerTransferRecord.setRealMoney(realMoney);
		consumerTransferRecord.setUserPayAfterDiscount(realMoney);
        LocalDateTime now = LocalDateTime.now();
        consumerTransferRecord.setCreateTime(now);
        consumerTransferRecord.setUpdateTime(now);
        consumerTransferRecord.setPayType(payType);
        consumerTransferRecord.setAssociateId(associateId);
        consumerTransferRecord.setOrderStatus(OrderStatus.Normal.getCode());
        save(consumerTransferRecord);
        return consumerTransferRecord.getId();
    }

    @Override
    public Result<PgPage<ConsumerTransferRecordVO>> getConsumerTransferRecordList(Long userId, Integer pageNo) {
        IPage<ConsumerTransferRecordVO> mapPage = new Page<>(pageNo, 10);
        List<ConsumerTransferRecordVO> list = baseMapper.getConsumerTransferRecordList(userId, mapPage);
        return Result.createSuccessData(PgPage.of(mapPage.setRecords(list)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "ConsumptionRefundLock:", param = "#dto.transactionId")
    public Result consumptionRefund(Long businessId, ConsumptionRefundDTO dto) {
		ConsumerTransferRecord consumerTransferRecord = getById(dto.getTransactionId());
		if (!consumerTransferRecord.getDestId().equals(businessId)) {
			return Result.createFail(TipConstant.NOT_ALLOW);
		}
		if (OrderStatus.Refund.getCode() == consumerTransferRecord.getOrderStatus()) {
			return Result.createFail(TipConstant.DO_NOT_REPEAT_REFUND);
		}
		Business business = PGTalkUserCache.getBusiness(businessId);
		if (Func.isEmpty(business)) {
			return Result.createFail(TipConstant.NOT_ALLOW);
		}
		ConsumerRefundRecord consumerRefundRecord = consumerRefundRecordService.getConsumerRefundRecord(consumerTransferRecord.getId());
		if (Objects.nonNull(consumerRefundRecord)) {
			return Result.createFail(TipConstant.DO_NOT_REPEAT_REFUND);
		}
		R validatePayPwd = appUserClient.validatePayPwd(businessId, dto.getPayPwd());
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		Long userId = consumerTransferRecord.getUserId();

		BigDecimal realMoney = consumerTransferRecord.getRealMoney();  //实际金额

		BigDecimal amount = consumerTransferRecord.getAmount();   //付款金额

		BigDecimal merchantRealMoney = consumerTransferRecord.getMerchantRealMoney();  //商家实际到账金额

		BigDecimal balance = walletService.getBalance(businessId, WalletAccountEnum.商家账户);
		if (balance.compareTo(realMoney) < 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		boolean isCreditCard = PayType.信用卡.getCode() == consumerTransferRecord.getPayType();
		boolean isRefundPGP = false;
		if (isCreditCard) {
			CreditCardConsumerRecord creditCardConsumerRecord = creditCardApiClient.getCreditCardConsumerRecord(consumerTransferRecord.getId().toString(), OrderType.QRCode.getCode()).getData();
			if (Func.isEmpty(creditCardConsumerRecord)) {
				return Result.createFail(TipConstant.ERROR);
			}
			// 中国信托
			if (CreditCardType.ctcb.name().equals(creditCardConsumerRecord.getCreditCardType())) {
				consumerRefundRecordService.saveConsumerRefundRecord(userId, businessId, consumerTransferRecord.getId(), consumerTransferRecord.getAssociateId(), realMoney, amount, merchantRealMoney, consumerTransferRecord.getPayType(), RefundStatus.PENDING.getCode(), dto.getRemark(), "");
				return Result.createSimpleSuccess(TipConstant.APPLY_SUCCESSFULLY);
			}
			// 永丰
			if (CreditCardType.sinopac.name().equals(creditCardConsumerRecord.getCreditCardType())) {
				// 若是交易已核销 则直接退PGP给用户
				if (creditCardConsumerRecord.getClearStatus() == 1) {
					isRefundPGP = true;
				} else {
					R result = creditCardApiClient.sinopacRefund(consumerTransferRecord.getId().toString(), OrderType.QRCode.getCode());
					if (!result.isSuccess()) {
						return Result.fail(result.getCode(), result.getMsg());
					}
				}
			}
		} else {
			isRefundPGP = true;
		}

		Long recordId = consumerRefundRecordService.saveConsumerRefundRecord(userId, businessId, consumerTransferRecord.getId(), consumerTransferRecord.getAssociateId(), realMoney, amount, merchantRealMoney, consumerTransferRecord.getPayType(), RefundStatus.SUCCESS.getCode(), dto.getRemark(), "");

		// 商家扣款
		walletService.updateWallet(businessId, merchantRealMoney, -1, WalletAccountEnum.商家账户);
		WalletHistory businessHistory = new WalletHistory();
		businessHistory.setUserId(businessId);
		businessHistory.setMoneyType(MoneyTypeEnum.消费退款支出.getCode());
		businessHistory.setAmount(merchantRealMoney);
		businessHistory.setDestType(1);
		businessHistory.setDestId(userId);
		businessHistory.setMoneyDirect(-1);
		businessHistory.setContent(dto.getRemark());
		businessHistory.setRemark(dto.getRemark());
		businessHistory.setOccurTime(System.currentTimeMillis());
		businessHistory.setExtendData(recordId.toString());
		businessHistory.setWalletType(WalletAccountEnum.商家账户.getCode());
		walletHistoryService.save(businessHistory);

		if (isRefundPGP) {
			// 会员入款
			walletService.updateWallet(userId, realMoney, 1,WalletAccountEnum.普通账户);
			WalletHistory memberHistory = new WalletHistory();
			memberHistory.setUserId(userId);
			memberHistory.setMoneyType(isCreditCard ? MoneyTypeEnum.信用卡消费退款收入.getCode() : MoneyTypeEnum.消费退款收入.getCode());
			memberHistory.setAmount(realMoney);
			memberHistory.setDestType(1);
			memberHistory.setDestId(businessId);
			memberHistory.setMoneyDirect(1);
			memberHistory.setContent(dto.getRemark());
			memberHistory.setRemark(dto.getRemark());
			memberHistory.setOccurTime(System.currentTimeMillis());
			memberHistory.setExtendData(recordId.toString());
			memberHistory.setWalletType(WalletAccountEnum.普通账户.getCode());
			walletHistoryService.save(memberHistory);
		}
		consumerTransferRecord.setOrderStatus(OrderStatus.Refund.getCode());
		consumerTransferRecord.setUpdateTime(LocalDateTime.now());
		boolean update = updateById(consumerTransferRecord);
		if (update) {
			if (isCreditCard) {
				// 信用卡需要作廢發票
				asyncTaskExecutor.execute(() -> electronInvoiceService.invoiceVoid(consumerTransferRecord.getUserId(), consumerTransferRecord.getId().toString(), OrderType.QRCode.getCode(), "用戶要求退款,發票作廢"));
			}
			// 通知用户
			ImMessage message = msgFactory.refundNotice(businessId, business.getNickName(), business.getAvatar(), userId, business.getId(), 0, realMoney);
			producerManger.sendForwardAndStoreMsg(message, userId);
		}
		return Result.createSimpleSuccess(TipConstant.REFUND_SUCCESSFULLY);
	}

	@Override
	public R<Long> qrCodeCreditCardPaySuccess(Long userId,Long destId, String extendData, String associateId) {
		ImUser destUser = PGTalkUserCache.getImUser(destId);
		DiscountActivityPayBO qrCodePayBO = JSON.parseObject(extendData, DiscountActivityPayBO.class);
		BigDecimal amount = qrCodePayBO.getAmount();
		if (qrCodePayBO.getPtDiscountMoney().compareTo(BigDecimal.ZERO) > 0) {
			// 付款人保存PT交易记录
			saveFromPtWalletHistoryAndUpdateWallet(amount, qrCodePayBO.getUserPayAfterDiscount(), qrCodePayBO.getPtDiscountMoney(), userId, destUser);
		}
		BigDecimal merchantRealMoney = qrCodePayBO.getMerchantMoneyAfterDiscount().subtract(qrCodePayBO.getPtMerchantBearMoney());
		int updateWallet = walletService.updateWallet(destId, merchantRealMoney, 1, WalletAccountEnum.商家账户);
		if (updateWallet > 0) {
			ImUser user = PGTalkUserCache.getImUser(userId);
			// 收款人，保存到交易记录
			WalletHistory walletHis = new WalletHistory();
			walletHis.setAmount(qrCodePayBO.getRealMoney());
			walletHis.setDestId(userId);
			walletHis.setDestType(IMConstants.MSG_FROM_P2P);
			walletHis.setMoneyDirect(1);
			walletHis.setMoneyType(MoneyTypeEnum.信用卡支付收入.getCode());
			walletHis.setOccurTime(System.currentTimeMillis());
			walletHis.setUserId(destId);
			walletHis.setContent(user.getNickName());
			walletHis.setExtendData(associateId);
			walletHis.setWalletType(WalletAccountEnum.商家账户.getCode());
			String businessRemark = "訂單金額: %s, 商家提供優惠金額: %s, PT活動商家優惠金額: %s";
			walletHis.setRemark(String.format(businessRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(qrCodePayBO.getMerchantBearMoney()), MoneyFormatUtils.toString(qrCodePayBO.getPtMerchantBearMoney())));
			walletHistoryService.save(walletHis);

			BigDecimal companyBearMoney = qrCodePayBO.getCompanyBearMoney();  //公司承擔
			BigDecimal discountMoney = qrCodePayBO.getDiscountMoney();  	//用戶折扣金額
			BigDecimal userPayAfterDiscount = qrCodePayBO.getUserPayAfterDiscount();	//用户折扣后支付金额
			BigDecimal ptCompanyBearMoney = qrCodePayBO.getPtCompanyBearMoney();	//商家承担
			BigDecimal ptDiscountMoney = qrCodePayBO.getPtDiscountMoney();	//用户折扣PT金额

			Long transactionId = saveConsumerTransferRecord(userId, destId, walletHis.getId(), qrCodePayBO);

			if (companyBearMoney.compareTo(BigDecimal.ZERO) > 0) {
				WalletHistory bearMoneyHistory = new WalletHistory();
				bearMoneyHistory.setAmount(companyBearMoney);
				bearMoneyHistory.setDestId(user.getId());
				bearMoneyHistory.setDestType(IMConstants.MSG_FROM_P2P);
				bearMoneyHistory.setMoneyDirect(1);
				bearMoneyHistory.setMoneyType(MoneyTypeEnum.公司承担折扣金额.getCode());
				bearMoneyHistory.setOccurTime(System.currentTimeMillis());
				bearMoneyHistory.setUserId(destId);
				bearMoneyHistory.setContent(MoneyTypeEnum.公司承担折扣金额.getValue());
				String fromRemark = "訂單金額: %s, 折扣金額: %s";
				bearMoneyHistory.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(discountMoney)));
				bearMoneyHistory.setExtendData(transactionId.toString());
				bearMoneyHistory.setWalletType(WalletAccountEnum.商家账户.getCode());
				walletHistoryService.save(bearMoneyHistory);
			}
			if (ptCompanyBearMoney.compareTo(BigDecimal.ZERO) > 0) {
				WalletHistory bearMoneyHistory = new WalletHistory();
				bearMoneyHistory.setAmount(ptCompanyBearMoney);
				bearMoneyHistory.setDestId(user.getId());
				bearMoneyHistory.setDestType(IMConstants.MSG_FROM_P2P);
				bearMoneyHistory.setMoneyDirect(1);
				bearMoneyHistory.setMoneyType(MoneyTypeEnum.PT公司承擔金額.getCode());
				bearMoneyHistory.setOccurTime(System.currentTimeMillis());
				bearMoneyHistory.setUserId(destId);
				bearMoneyHistory.setContent(MoneyTypeEnum.PT公司承擔金額.getValue());
				String fromRemark = "訂單金額: %s, 折扣活動後訂單金額: %s, PT折扣金額: %s";
				bearMoneyHistory.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(userPayAfterDiscount), MoneyFormatUtils.toString(ptDiscountMoney)));
				bearMoneyHistory.setExtendData(transactionId.toString());
				bearMoneyHistory.setWalletType(WalletAccountEnum.商家账户.getCode());
				walletHistoryService.save(bearMoneyHistory);
			}
			if (Func.isNotBlank(qrCodePayBO.getCouponId())) {
				couponClient.updateUserCouponStatus(userId, qrCodePayBO.getCouponId(), CouponStatus.USED.getCode(), OrderType.QRCode.getCode(), transactionId.toString());
			}
			// 通知收款人，已到账
			String name, businessId, avatar;
			Business business = PGTalkUserCache.getBusiness(destId);
			if (Func.isNotEmpty(business)) {
				name = business.getNickName();
				businessId = business.getId().toString();
				avatar = business.getAvatar();
			} else {
				name = destUser.getNickName();
				businessId = destId.toString();
				avatar = destUser.getHeadUrl();
			}

			if (Func.isNotEmpty(business) && YesNoEnum.是.getCode().equals(business.getIsCreateInvoice())) {
				asyncTaskExecutor.execute(() -> electronInvoiceService.createInvoice(userId, transactionId.toString(), OrderType.QRCode.getCode(), qrCodePayBO.getRealMoney()));
			}

			// 通知用户消费成功
			ImMessage message = msgFactory.creditCardConsumerNotice(destId, userId, name, avatar, 0, businessId, qrCodePayBO.getRealMoney(),qrCodePayBO.getPtDiscountMoney());
			producerManger.sendForwardAndStoreMsg(message, userId);

			// 通知商家支付成功
			ImMessage msg = msgFactory.receiveMoneyNotice(userId, destId, merchantRealMoney, user, user.getName(), "");
			producerManger.sendForwardAndStoreMsg(msg, destId);

			//消費滿額贈送
			ConsumerPresentationRecordActivity activity = new ConsumerPresentationRecordActivity();
			activity.setUserId(userId);
			activity.setDestId(destId);
			activity.setRealMoney(qrCodePayBO.getRealMoney());
			fanoutSender.sendConsumerMsg(activity);

			return R.data(transactionId);
		}
		return R.fail(TipConstant.PAY_ERROR);
	}

	// 付款人PT交易流水
	private void saveFromPtWalletHistoryAndUpdateWallet (BigDecimal amount, BigDecimal userPayAfterDiscount,BigDecimal ptDiscountMoney,Long userId, ImUser destUser) {
		// 付款人，保存到交易记录
		WalletHistory fromWalletHis = new WalletHistory();
		fromWalletHis.setAmount(ptDiscountMoney);
		fromWalletHis.setDestId(destUser.getId());
		fromWalletHis.setDestType(IMConstants.MSG_FROM_P2P);
		fromWalletHis.setMoneyDirect(-1);
		fromWalletHis.setMoneyType(MoneyTypeEnum.掃碼付PT數量給商家.getCode());
		fromWalletHis.setOccurTime(System.currentTimeMillis());
		fromWalletHis.setUserId(userId);
		fromWalletHis.setContent(destUser.getName());
		String fromRemark = "訂單金額: %s,商家優惠折扣後金額: %s,PT折扣金額: %s";
		fromWalletHis.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(amount),MoneyFormatUtils.toString(userPayAfterDiscount),MoneyFormatUtils.toString(ptDiscountMoney)));
		fromWalletHis.setWalletType(WalletAccountEnum.PT账户.getCode());
		walletHistoryService.save(fromWalletHis);
		// 付款人，更新wallet
		walletService.updateWallet(userId, ptDiscountMoney, -1, WalletAccountEnum.PT账户);
	}

	private Long saveConsumerTransferRecord(Long userId, Long destId, Long transactionId, DiscountActivityPayBO qrCodePayBO) {
		// 保存消费记录
		ConsumerTransferRecord consumerTransferRecord = new ConsumerTransferRecord();
		consumerTransferRecord.setUserId(userId);
		consumerTransferRecord.setDestId(destId);
		consumerTransferRecord.setAmount(qrCodePayBO.getAmount());
		// 優惠券折扣
		consumerTransferRecord.setCouponId(qrCodePayBO.getCouponId());
		consumerTransferRecord.setCouponDiscountMoney(qrCodePayBO.getCouponDiscountMoney());
		consumerTransferRecord.setUserPayAfterCouponDiscount(qrCodePayBO.getUserPayAfterCouponDiscount());
		consumerTransferRecord.setMerchantMoneyAfterCouponDiscount(qrCodePayBO.getMerchantMoneyAfterCouponDiscount());
		// 优惠折扣活动
		consumerTransferRecord.setDiscount(qrCodePayBO.getDiscountMoney());
		consumerTransferRecord.setCompanyBearMoney(qrCodePayBO.getCompanyBearMoney());
		consumerTransferRecord.setMerchantBearMoney(qrCodePayBO.getMerchantBearMoney());
		consumerTransferRecord.setUserPayAfterDiscount(qrCodePayBO.getUserPayAfterDiscount());
		consumerTransferRecord.setMerchantMoneyAfterDiscount(qrCodePayBO.getMerchantMoneyAfterDiscount());
		consumerTransferRecord.setMerchantDiscountId(qrCodePayBO.getMerchantDiscountId());
		// PT活动
		consumerTransferRecord.setPtDiscountMoney(qrCodePayBO.getPtDiscountMoney());
		consumerTransferRecord.setPtCompanyBearMoney(qrCodePayBO.getPtCompanyBearMoney());
		consumerTransferRecord.setPtMerchantBearMoney(qrCodePayBO.getPtMerchantBearMoney());
		consumerTransferRecord.setRealMoney(qrCodePayBO.getRealMoney());
		consumerTransferRecord.setMerchantRealMoney(qrCodePayBO.getMerchantMoneyAfterDiscount().subtract(qrCodePayBO.getPtMerchantBearMoney()));
		consumerTransferRecord.setPtDiscountId(qrCodePayBO.getPtDiscountId());
		LocalDateTime now = LocalDateTime.now();
		consumerTransferRecord.setCreateTime(now);
		consumerTransferRecord.setUpdateTime(now);
		consumerTransferRecord.setPayType(PayType.信用卡.getCode());
		consumerTransferRecord.setAssociateId(transactionId.toString());  //关联ID
		consumerTransferRecord.setOrderStatus(OrderStatus.Normal.getCode());  //支付狀態
		consumerTransferRecord.setOrderType(1);
		this.save(consumerTransferRecord);
		return consumerTransferRecord.getId();
	}

	@Override
	public Integer getConsumerPresentation(Long userId, Long destId, LocalDateTime startTime, LocalDateTime endTime) {
		return baseMapper.selectConsumerPresentation(userId,destId,startTime,endTime);
	}
}
