package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.ConsumerPresentationActivityCondition;

import java.math.BigDecimal;
import java.util.List;

/**
 * 消費贈送活動條件 實現類
 *
 */
public interface ConsumerPresentationActivityConditionService extends IService<ConsumerPresentationActivityCondition> {

	/**
	 * 獲取贈送條件
	 *
	 * @param activityId 活動ID
	 */
	List<ConsumerPresentationActivityCondition> getConsumerPresentation(Long activityId, BigDecimal money);
}
