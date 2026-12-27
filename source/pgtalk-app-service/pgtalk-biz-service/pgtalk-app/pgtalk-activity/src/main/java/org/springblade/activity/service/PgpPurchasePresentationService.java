package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.finance.entity.ConsumerDiscountActivity;

import java.math.BigDecimal;
import java.util.List;

/**
 * 購買PGP滿贈活動 實現類
 */
public interface PgpPurchasePresentationService extends IService<PgpPurchasePresentation> {

	PgpPurchasePresentation getPgpActivity(Integer activityType,Integer giftWayType,Integer status);

	/**
	 * 首次購點滿贈
	 */
	void firstPurchaseGiftActivity(Long userId, BigDecimal money, Integer rechargeMode);

	/**
	 * 購點滿贈
	 *
	 */
	void fullPresentationActivity(Long userId, String rechargeId, BigDecimal money, Integer rechargeMode);
}
