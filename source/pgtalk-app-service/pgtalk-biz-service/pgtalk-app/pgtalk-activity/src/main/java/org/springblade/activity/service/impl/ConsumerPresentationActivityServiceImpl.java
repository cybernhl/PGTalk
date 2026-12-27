package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.service.ConsumerPresentationActivityConditionService;
import org.springblade.activity.service.ConsumerPresentationActivityService;
import org.springblade.activity.service.ConsumerPresentationRecordService;
import org.springblade.activity.utils.MessageFactory;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.entity.ConsumerPresentationActivity;
import org.springblade.im.activity.entity.ConsumerPresentationActivityCondition;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.feign.ITransReturnClient;
import org.springblade.im.mapper.ConsumerPresentationActivityMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ConsumerPresentationActivityServiceImpl extends ServiceImpl<ConsumerPresentationActivityMapper, ConsumerPresentationActivity> implements ConsumerPresentationActivityService {

	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private ConsumerPresentationActivityConditionService conditionService;
	@Autowired
	private ConsumerPresentationRecordService presentationRecordService;
	@Autowired
	private ITransReturnClient transReturnClient;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;


	@Override
	public List<ConsumerPresentationActivity> getConsumerPresentationActivity(Long merchantId) {
		String merchantStr = "%" + merchantId + "%";
		return baseMapper.selectConsumerPresentationActivity(merchantStr);
	}


	/**
	 * 消費贈送
	 *
	 * @param userId
	 * @param money
	 */
	@Override
	@GlobalTransactional
	public void getSingleConsumerPresentation(Long userId, Long merchantId, BigDecimal money) {
		//獲取活動列表
		List<ConsumerPresentationActivity> consumerPresentationList = getConsumerPresentationActivity(merchantId);
		if (consumerPresentationList.isEmpty()) {
			log.info("=====用戶:{}該没有開啓的活动,商家：{}====", userId, merchantId);
			return;
		}
		//遍歷活動列表
		for (ConsumerPresentationActivity consumerPresentationActivity : consumerPresentationList) {
			//消費贈送方式：0：單次  1：限制次數
			Integer consumptionGiftType = consumerPresentationActivity.getConsumptionGiftType();
			if (consumptionGiftType == 0) {
				//獲取活動id
				Long id = consumerPresentationActivity.getId();
				//獲取對應活動的條件
				Optional<ConsumerPresentationActivityCondition> consumerCondition = conditionService.getConsumerPresentation(id, money).stream().findFirst();
				if (!consumerCondition.isPresent()) {
					log.info("=====活動:{}活動不存在====", consumerCondition);
					return;
				}
				//獲取贈送條件
				ConsumerPresentationActivityCondition activityCondition = consumerCondition.get();
				buildGiftType(userId, merchantId, money, consumerPresentationActivity, activityCondition);
			}
			if (consumptionGiftType == 1) {
				//獲取活動id
				Long id = consumerPresentationActivity.getId();
				//獲取活動次數
				Integer activityCount = consumerPresentationActivity.getCount();
				//活動時間
/*				String startTime = DateUtils.format(consumerPresentationActivity.getStartTime(), "yyyy-MM-dd HH:mm:ss");
				String endTime = DateUtils.format(consumerPresentationActivity.getEndTime(), "yyyy-MM-dd HH:mm:ss");
				//查詢消費記錄表
				Integer consumerPresentation = transReturnClient.getConsumerPresentation(userId, merchantId, startTime, endTime);
				if (consumerPresentation == null) {
					consumerPresentation = 0;
				}*/
				Date startTime = consumerPresentationActivity.getStartTime();
				Date endTime = consumerPresentationActivity.getEndTime();
				//查詢贈送記錄表
				Integer RecordActivityCount = presentationRecordService.getConsumerPresentationRecordList(userId, merchantId, startTime,endTime,id);
				//判斷次數是否用完
				if (activityCount.compareTo(RecordActivityCount) > 0) {
					//獲取符合金額的條件
					Optional<ConsumerPresentationActivityCondition> limitCondition = conditionService.getConsumerPresentation(id, money).stream().findFirst();
					if (!limitCondition.isPresent()) {
						log.info("=====活動:{}活動不存在====", limitCondition);
						return;
					}
					ConsumerPresentationActivityCondition limitActivityCondition = limitCondition.get();
					buildGiftType(userId, merchantId, money, consumerPresentationActivity, limitActivityCondition);
				} else {
					log.info("=====用户已沒有獎勵次數:{}, 活动:{}====", userId, consumerPresentationActivity.getActivityName());
					return;
				}
			}
		}
	}


	/**
	 * 贈送方式構建
	 */
	public void buildGiftType(Long userId, Long merchantId, BigDecimal money, ConsumerPresentationActivity consumerActivity, ConsumerPresentationActivityCondition activityCondition) {
		//固定比例贈送
		if (activityCondition.getPresentationType() == 0) {
			buildFixedGift(userId, merchantId, money, consumerActivity, activityCondition);
		}
		//按比例贈送
		if (activityCondition.getPresentationType() == 1) {
			buildProportionalGift(userId, money, merchantId, consumerActivity, activityCondition);
		}
	}

	/**
	 * 固定贈送
	 */
	public void buildFixedGift(Long userId, Long merchantId, BigDecimal money, ConsumerPresentationActivity consumerActivity, ConsumerPresentationActivityCondition activityCondition) {
		//活動id
		Long activityId = consumerActivity.getId();
		//獲取固定贈送金額
		BigDecimal giftAmount = activityCondition.getGiftAmount();
		BigDecimal userAmount = giftAmount;
		//計算公司承擔
		BigDecimal company = MoneyFormatUtils.div(BigDecimal.valueOf(consumerActivity.getCompanyProportion()), new BigDecimal("100"), 2, BigDecimal.ROUND_DOWN);
		BigDecimal companyProportion = MoneyFormatUtils.mul(userAmount, company, 2, BigDecimal.ROUND_DOWN);
		//商家承擔部分
		BigDecimal businessProportion = giftAmount.subtract(companyProportion);
		//保存記錄
		String recordId = String.valueOf(presentationRecordService.saveConsumerPresentationRecord(userId, merchantId, money, activityId, consumerActivity.getConsumptionGiftType(), activityCondition.getGiftType(),
			activityCondition.getGiftAmount(), activityCondition.getGradeType(), companyProportion, businessProportion, consumerActivity.getCount()));
		//用戶流水
		saveWalletHistory(userId, userAmount, consumerActivity.getActivityName(), recordId, activityCondition);
		//商家流水
		saveMerchantBearsReward(merchantId, businessProportion, recordId, consumerActivity.getActivityName());

		// 贈送通知
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg = msgFactory.consumerPresentationNotice(user, money, activityCondition.getGiftAmount(), BigDecimal.valueOf(0), activityCondition.getPresentationType());
		producerManger.sendForwardAndStoreMsg(msg, userId);
	}

	/**
	 * 按比例贈送
	 */
	public void buildProportionalGift(Long userId, BigDecimal money, Long merchantId, ConsumerPresentationActivity consumerActivity, ConsumerPresentationActivityCondition activityCondition) {
		//計算比例
		BigDecimal percentage = MoneyFormatUtils.div(activityCondition.getGiftAmount(), new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
		//計算用戶能拿到的金額
		BigDecimal presentationAmount = MoneyFormatUtils.mul(money, percentage, 0, BigDecimal.ROUND_HALF_UP);
		//贈送金額
		BigDecimal userAmount;
		if (presentationAmount.compareTo(activityCondition.getGiftAmountMax()) >= 0) {
			userAmount = activityCondition.getGiftAmountMax();
			//計算公司承擔
			BigDecimal company = MoneyFormatUtils.div(BigDecimal.valueOf(consumerActivity.getCompanyProportion()), new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
			BigDecimal companyProportion = MoneyFormatUtils.mul(userAmount, company, 0, BigDecimal.ROUND_HALF_UP);
			//商家承擔部分
			BigDecimal businessProportion = userAmount.subtract(companyProportion);
			//保存流水
			String recordId = String.valueOf(presentationRecordService.saveConsumerPresentationRecord(userId, merchantId, money, consumerActivity.getId(),
				consumerActivity.getConsumptionGiftType(), activityCondition.getGiftType(),
				userAmount, activityCondition.getGradeType(), companyProportion, businessProportion, consumerActivity.getCount()));
			//用戶流水
			saveWalletHistory(userId, userAmount, consumerActivity.getActivityName(), recordId, activityCondition);
			//商家流水
			saveMerchantBearsReward(merchantId, businessProportion, recordId, consumerActivity.getActivityName());

		} else {
			userAmount = presentationAmount;
			//計算公司承擔
			BigDecimal company = MoneyFormatUtils.div(BigDecimal.valueOf(consumerActivity.getCompanyProportion()), new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
			BigDecimal companyProportion = MoneyFormatUtils.mul(userAmount, company, 0, BigDecimal.ROUND_HALF_UP);
			//商家承擔部分
			BigDecimal businessProportion = userAmount.subtract(companyProportion);
			//保存流水
			String recordId = String.valueOf(presentationRecordService.saveConsumerPresentationRecord(userId, merchantId, money, consumerActivity.getId(),
				consumerActivity.getConsumptionGiftType(), activityCondition.getGiftType(),
				presentationAmount, activityCondition.getGradeType(), companyProportion, businessProportion, consumerActivity.getCount()));
			//用戶流水
			saveWalletHistory(userId, userAmount, consumerActivity.getActivityName(), recordId, activityCondition);
			//商家流水
			saveMerchantBearsReward(merchantId, businessProportion, recordId, consumerActivity.getActivityName());
		}
		// 贈送通知
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg = msgFactory.consumerPresentationNotice(user, money, userAmount,activityCondition.getGiftAmount(),activityCondition.getPresentationType());
		producerManger.sendForwardAndStoreMsg(msg, userId);
	}

	/**
	 * 用戶贈送 流水明細
	 *
	 * @param userId
	 * @param userAmount
	 * @param content
	 * @param recordId
	 * @param activityCondition
	 * @return
	 */
	private String saveWalletHistory(Long userId, BigDecimal userAmount, String content, String recordId, ConsumerPresentationActivityCondition activityCondition) {
		R<Long> singleTransaction = null;
		switch (activityCondition.getGiftType()) {
			case 0:
				singleTransaction = financeClient.singleTransaction(userId, userId, userAmount, content, recordId, 1, WalletAccountEnum.普通账户.getCode(), MoneyTypeEnum.消費滿額贈送.getCode());
				break;
			case 1:
				singleTransaction = financeClient.singleTransaction(userId, userId, userAmount, content, recordId, 1, WalletAccountEnum.PT账户.getCode(), MoneyTypeEnum.消費滿額贈送.getCode());
				break;
		}
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}
		return singleTransaction.getData().toString();
	}

	/**
	 * 商家承擔 流水明細
	 */
	public String saveMerchantBearsReward(Long merchantId, BigDecimal userAmount, String recordId, String activityName) {
		R<Long> singleTransaction = financeClient.singleTransaction(merchantId, merchantId, userAmount, activityName, recordId, -1, WalletAccountEnum.商家账户.getCode(), MoneyTypeEnum.消費滿額贈送商家承擔部分.getCode());
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}
		return singleTransaction.getData().toString();
	}
}
