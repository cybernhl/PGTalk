package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.enums.PgpActivity;
import org.springblade.activity.enums.PgpGiftWay;
import org.springblade.activity.service.PgpPresentationRecordService;
import org.springblade.activity.service.PgpPurchasePresentationConditionService;
import org.springblade.activity.service.PgpPurchasePresentationService;
import org.springblade.activity.utils.MessageFactory;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.PgpPresentationRecord;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.activity.entity.PgpPurchasePresentationCondition;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IDiamondClient;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.feign.ILineRechargeRecordClient;
import org.springblade.im.mapper.PgpPurchasePresentationMapper;
import org.springblade.im.third.feign.IPgPayClient;
import org.springblade.im.third.feign.IThirdPgPayClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PgpPurchasePresentationServiceImpl extends ServiceImpl<PgpPurchasePresentationMapper, PgpPurchasePresentation> implements PgpPurchasePresentationService {

	@Autowired
	private PgpPresentationRecordService presentationRecordService;
	@Autowired
	private PgpPurchasePresentationConditionService presentationconditionService;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private ILineRechargeRecordClient lineRechargeRecordClient;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private IDiamondClient diamondClient;
	@Autowired
	private IThirdPgPayClient thirdPgPayClient;

	@Override
	public PgpPurchasePresentation getPgpActivity(Integer activityType, Integer giftWayType, Integer rechargeMode) {
		Date now = DateUtils.now();
		return this.lambdaQuery()
			.le(PgpPurchasePresentation::getStartTime, now)
			.ge(PgpPurchasePresentation::getEndTime, now)
			.eq(PgpPurchasePresentation::getActivityType, activityType)
			.eq(PgpPurchasePresentation::getGiftWayType, giftWayType)
			.eq(PgpPurchasePresentation::getRechargeMode, rechargeMode)
			.eq(PgpPurchasePresentation::getStatus, IsEnable.enabled.getCode())
			.one();
	}

	/**
	 * 首次購點滿贈
	 */
	@Override
	@GlobalTransactional
	public void firstPurchaseGiftActivity(Long userId, BigDecimal money, Integer rechargeMode) {
		PgpPurchasePresentation pgpActivity = getPgpActivity(PgpActivity.首次購點贈送.getCode(), PgpGiftWay.單次.getCode(), rechargeMode);
		if (pgpActivity == null){
			log.info("=====没有開啓的購點單次滿贈活动====");
			return;
		}
		if (presentationRecordService.getPresentationRecord(userId, pgpActivity.getId(), rechargeMode)) {
			log.info("=====用户:{}查詢到用戶參與了首次購點滿足活動====", userId);
			return;
		}
		Long activityId = pgpActivity.getId();
		//判斷符合金額的贈送
		Optional<PgpPurchasePresentationCondition> condition = presentationconditionService.getPresentationCondition(activityId, money).stream().findFirst();
		if (!condition.isPresent()) {
			log.info("=====購點單次滿贈活动條件不存在:{}====", pgpActivity.getId());
			return;
		}
		//獲取活動條件
		PgpPurchasePresentationCondition presentationCondition = condition.get();
		buildPresentation(userId, money, presentationCondition, pgpActivity);
	}

	public List<PgpPurchasePresentation> getPgpActivityList(Integer activityType, Integer rechargeMode) {
		Date now = DateUtils.now();
		return this.lambdaQuery()
			.le(PgpPurchasePresentation::getStartTime, now)
			.ge(PgpPurchasePresentation::getEndTime, now)
			.eq(PgpPurchasePresentation::getActivityType, activityType)
			.eq(PgpPurchasePresentation::getRechargeMode, rechargeMode)
			.eq(PgpPurchasePresentation::getStatus, IsEnable.enabled.getCode())
			.list();
	}

	/**
	 * 購點滿贈
	 *
	 * @param userId
	 * @param money
	 */
	@Override
	@GlobalTransactional
	public void fullPresentationActivity(Long userId, String rechargeId, BigDecimal money, Integer rechargeMode) {
		//獲取活動列表
		List<PgpPurchasePresentation> pgpPurchasePresentationList = getPgpActivityList(PgpActivity.購點贈送.getCode(), rechargeMode);
		if (pgpPurchasePresentationList.size() == 0){
			log.info("=====没有開啓的購點滿贈活动====");
			return;
		}
		for (PgpPurchasePresentation purchasePresentation : pgpPurchasePresentationList) {
			Integer giftWayType = purchasePresentation.getGiftWayType();
			if (giftWayType ==  PgpGiftWay.單次.getCode()) {
				log.info("=====用户:{}, 开始处理單次活动:{}====", userId, purchasePresentation.getActivityName());
				//判斷符合金額的贈送
				Optional<PgpPurchasePresentationCondition> condition = presentationconditionService.getPresentationCondition(purchasePresentation.getId(), money).stream().findFirst();
				if (!condition.isPresent()) {
					log.info("=====活動:{}活動不存在====", condition);
					return;
				}
				PgpPurchasePresentationCondition presentationCondition = condition.get();
				buildPresentation(userId, money, presentationCondition, purchasePresentation);
			}
			if (giftWayType ==  PgpGiftWay.纍計.getCode()) {
				log.info("=====用户:{}, 开始处理纍計活动:{}====", userId, purchasePresentation.getActivityName());
				//獲取活動時間
				long startTime = purchasePresentation.getStartTime().getTime();
				long endTime = purchasePresentation.getEndTime().getTime();
				//獲取活動時間内用戶購買金額總數
				BigDecimal counts;
				if (rechargeMode == 1) {
					counts = thirdPgPayClient.sumThirdRechargePgTotal(userId, rechargeId, startTime, endTime).getData();
				} else {
					counts = lineRechargeRecordClient.getListByUserId(userId, Func.toLong(rechargeId), startTime, endTime).getData();
				}
				BigDecimal sumMoney = money.add(counts);
				//判斷符合金額的贈送
				List<PgpPurchasePresentationCondition> conditionList = presentationconditionService.getMaxPresentationCondition(purchasePresentation.getId(), sumMoney);
				log.info("=====可參與活動分級總數:{}====", conditionList.stream().count());
				if (conditionList.size() == 0) {
					log.info("=====活動:{}没有符合條件的活动====", purchasePresentation.getId());
					return;
				}
				Map<Integer, List<PgpPresentationRecord>> map = presentationRecordService.getPgpPresentationRecordList(userId, purchasePresentation.getId()).stream().filter(a -> a.getActivityId().equals(purchasePresentation.getId())).collect(Collectors.groupingBy(PgpPresentationRecord::getGradeType));
				//遍歷符合獎勵的條件
				for (PgpPurchasePresentationCondition presentationCondition : conditionList) {
					log.info("=====活动分级:{}====", presentationCondition.getGradeType());
					//查詢記錄表並將記錄表通過等級分組
					if (Func.isEmpty(map.get(presentationCondition.getGradeType()))) {
						buildPresentation(userId, sumMoney, presentationCondition, purchasePresentation);
						log.info("=====用户:{}, 領取金額：{}====", userId, presentationCondition.getGiftAmount());
					}
				}
			}
		}

	}

	/**
	 * 構建非首充購點贈送
	 */
	public void buildPresentation(Long userId, BigDecimal newMoney, PgpPurchasePresentationCondition presentationCondition, PgpPurchasePresentation presentation) {
		BigDecimal userAmount;
		if (presentationCondition.getPresentationType() == 0) {
			log.info("=====用户:{}, 固定金額：{}====", userId, presentationCondition.getGiftAmount());
			userAmount = presentationCondition.getGiftAmount();
		} else {
			userAmount = getProportionalGift(newMoney, presentationCondition);
			log.info("=====用户:{}, 按比例金額計算：{}====", userId, presentationCondition.getGiftAmount());
		}
		// 保存赠送记录
		Long recordId = presentationRecordService.saveActivityRecord(userId, presentationCondition.getActivityId(), presentation.getActivityType(), presentationCondition.getGiftType(), newMoney, userAmount, presentationCondition.getGradeType(), presentation.getRechargeMode());
		Long flowId = saveWalletHistory(userId, userAmount, presentation.getActivityName(), recordId.toString(), presentationCondition);
		int diamond = 2;
		//鑽石贈送記錄
		if (presentationCondition.getGiftType() == diamond) {
			buildDiamondTurnover(userId, recordId.toString(), userAmount, flowId);
		}
		// 贈送通知
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg = msgFactory.purchasePresentationNotice(user, newMoney, userAmount, presentationCondition.getGiftType());
		producerManger.sendForwardAndStoreMsg(msg, userId);
	}

	/**
	 * 按比例贈送
	 */
	public BigDecimal getProportionalGift(BigDecimal newMoney, PgpPurchasePresentationCondition presentationCondition) {
		//計算贈送金額
		BigDecimal percentage = MoneyFormatUtils.div(presentationCondition.getGiftAmount(), new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
		BigDecimal presentationAmount = MoneyFormatUtils.mul(newMoney, percentage, 0, BigDecimal.ROUND_HALF_UP);
		BigDecimal giftAmountMax = presentationCondition.getGiftAmountMax();
		//判斷用戶按比例贈送金額是否大於最大贈送金額
		BigDecimal userAmount;
		if (presentationAmount.compareTo(presentationCondition.getGiftAmountMax()) >= 0) {
			userAmount = giftAmountMax;
		} else {
			userAmount = presentationAmount;
		}
		return userAmount;
	}

	/**
	 * 購點滿贈 流水明細
	 *
	 * @param userId
	 * @param userAmount
	 * @param content
	 * @param recordId
	 * @param presentationCondition
	 * @return
	 */
	private Long saveWalletHistory(Long userId, BigDecimal userAmount, String content, String recordId, PgpPurchasePresentationCondition presentationCondition) {
		R<Long> singleTransaction = null;
		switch (presentationCondition.getGiftType()) {
			case 0:
				singleTransaction = financeClient.singleTransaction(userId, userId, userAmount, content, recordId, 1, WalletAccountEnum.普通账户.getCode(), MoneyTypeEnum.購點滿贈.getCode());
				break;
			case 1:
				singleTransaction = financeClient.singleTransaction(userId, userId, userAmount, content, recordId, 1, WalletAccountEnum.PT账户.getCode(), MoneyTypeEnum.購點滿贈.getCode());
				break;
			case 2:
				singleTransaction = financeClient.singleTransaction(userId, userId, userAmount, content, recordId, 1, WalletAccountEnum.钻石账户.getCode(), MoneyTypeEnum.購點滿贈.getCode());
				break;
		}
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}
		return singleTransaction.getData();
	}

	private void buildDiamondTurnover(Long userId,String recordId,BigDecimal amount,Long flowId){
		R<Long> diamondTurnover = diamondClient.saveActivityRecords(userId,recordId,amount,flowId);
		if (!diamondTurnover.isSuccess()){
			throw new ServiceException(diamondTurnover.getMsg());
		}
		log.info("=====用户:{}, 鑽石流水寫入成功:{}", userId, diamondTurnover);
	}
}
