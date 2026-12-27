package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.Activity;
import org.springblade.im.activity.entity.ActivityTime;
import org.springblade.im.activity.feign.IActivityClient;
import org.springblade.im.mq.producer.ProducerManger;
import org.springblade.im.service.*;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.util.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * Notice Feign
 *
 * @author Chill
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class ActivityClient implements IActivityClient {

	private IActivityService activityService;

	private IActivityTimeService activityTimeService;

	private ITalkMoneyActivityService talkMoneyActivityService;

	private IPopularizeSettlementRecordService popularizeSettlementRecordService;

	private ICouponActivityService couponActivityService;

	private IConcertScheduleService concertScheduleService;

	private IConcertActivityService concertActivityService;

	private IConcertOrderService concertOrderService;

	private ICouponTemplateService couponTemplateService;

	@Autowired
	private MessageFactory msgFactory;

	@Autowired
	private ProducerManger producerManger;

	@Override
	public R<List<Activity>> activityList() {
		return R.data(activityService.list());
	}

	@Override
	public R<List<ActivityTime>> activityTimeList(Long activityId) {
		return R.data(activityTimeService.getListByActivityId(activityId));
	}

	@Override
	public R sendActivityStartNotice(String params) {
		return activityService.sendActivityStartNotice(params);
	}

	@Override
	@RedisLock(value = "ConsumptionAwardLock")
	public R processingConsumptionAward(String date) {
		return talkMoneyActivityService.processingConsumptionAward(date);
	}

	@Override
	public R settlementPopularizeReward(String date) {
		return popularizeSettlementRecordService.settlementPopularizeReward(date);
	}

	@Override
	@RedisLock(value = "GiveOutRewardsLock", leaseTime = 60 * 60)
	public R giveOutRewards() {
		return popularizeSettlementRecordService.giveOutRewards();
	}

	/**
	 * 處理過期優惠券活動
	 */
	@Override
	public R handlingExpiredCouponCampaigns() {
		couponActivityService.handlingExpiredCouponCampaigns();
		return R.status(true);
	}

	/**
	 * 演唱會身心障礙優惠票審核通知
	 *
	 */
	@Override
	public void sendConcertTicketReviewNotice(Long userId,Integer auditStatus, String auditRemark, String auditTime) {
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isNotEmpty(user)) {
			ImMessage msg = msgFactory.concertTicketReviewNotice(user, auditStatus, auditRemark,auditTime);
			producerManger.sendForwardAndStoreMsg(msg, userId);
		}
	}

	/**
	 * 處理過期大型演唱會
	 */
	@Override
	public R handlingExpiredBigConcertActivity() {
		concertScheduleService.handlingExpiredBigConcertActivity();
		return R.status(true);
	}

	/**
	 * 處理過期校園演唱會
	 */
	@Override
	public R handlingExpiredConcertActivity() {
		concertActivityService.handlingExpiredConcertActivity();
		return R.status(true);
	}

	/**
	 * 處理過期未付款訂單審核狀態
	 */
	@Override
	public R handlingExpiredConcertOrder() {
		concertOrderService.handlingExpiredConcertOrder();
		return R.status(true);
	}

	/**
	 * 處理過期優惠券模板
	 */
	@Override
	public R handlingExpiredCouponTemplate() {
		return couponTemplateService.handlingExpiredCouponTemplate();
	}
}
