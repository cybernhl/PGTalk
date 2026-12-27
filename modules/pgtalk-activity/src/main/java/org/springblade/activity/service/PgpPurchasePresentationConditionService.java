package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.PgpPurchasePresentationCondition;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 購滿PGP贈送活動條件  實現類
 */

public interface PgpPurchasePresentationConditionService extends IService<PgpPurchasePresentationCondition> {
	/**
	 * 獲取贈送條件
	 *
	 * @param activityId 活動ID
	 */
	List<PgpPurchasePresentationCondition> getPresentationCondition(Long activityId,BigDecimal money);

	/**
	 * 獲取獎勵等級
	 * @param activityId
	 * @param money
	 * @return
	 */
	List<PgpPurchasePresentationCondition> getMaxPresentationCondition(Long activityId,BigDecimal money);
}
