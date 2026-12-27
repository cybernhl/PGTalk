package org.springblade.job.executor.jobhandler;

import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import com.xxl.job.core.log.XxlJobLogger;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springblade.core.tool.api.R;
import org.springblade.coupon.feign.ICouponClient;
import org.springblade.im.activity.feign.IActivityClient;
import org.springframework.stereotype.Component;

/**
 * 優惠券
 *
 * @author Tyd
 * @date 2022/02/19 15:17
 */
@Component
@AllArgsConstructor
public class PGTalkCouponJob {

	private static final Logger logger = LoggerFactory.getLogger(PGTalkCouponJob.class);

	private ICouponClient couponClient;

	private IActivityClient activityClient;

	/**
	 * 處理過期優惠券
	 */
	@XxlJob("handlingExpiredCoupons")
	public ReturnT<String> handlingExpiredConcertTickets(String param) {
		XxlJobLogger.log("PGTalk-JOB, 處理過期優惠券定時任務");
		R handlingExpiredCoupons = couponClient.handlingExpiredCoupons();
		if (handlingExpiredCoupons.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 處理優惠券過期活動
	 */
	@XxlJob("handlingExpiredCouponCampaigns")
	public ReturnT<String> handlingExpiredCouponCampaigns(String param) {
		XxlJobLogger.log("PGTalk-JOB, 處理優惠券過期活動定時任務");
		R handlingExpiredCouponCampaigns = activityClient.handlingExpiredCouponCampaigns();
		if (handlingExpiredCouponCampaigns.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 處理過期優惠券模板
	 */
	@XxlJob("handlingExpiredCouponTemplate")
	public ReturnT<String> handlingExpiredCouponTemplate(String param) {
		XxlJobLogger.log("PGTalk-JOB, 處理過期優惠券模板定時任務");
		R handlingExpiredCouponTemplate = activityClient.handlingExpiredCouponTemplate();
		if (handlingExpiredCouponTemplate.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

}
