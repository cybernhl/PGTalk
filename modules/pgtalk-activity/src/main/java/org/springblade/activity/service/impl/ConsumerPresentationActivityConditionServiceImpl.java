package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.service.ConsumerPresentationActivityConditionService;
import org.springblade.im.activity.entity.ConsumerPresentationActivityCondition;
import org.springblade.im.mapper.ConsumerPresentationActivityConditionMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 消費贈送活動條件
 */
@Service
public class ConsumerPresentationActivityConditionServiceImpl extends ServiceImpl<ConsumerPresentationActivityConditionMapper, ConsumerPresentationActivityCondition> implements ConsumerPresentationActivityConditionService {
	/**
	 * 獲取贈送條件
	 *
	 * @param activityId 活動ID
	 * @param money
	 */
	@Override
	public List<ConsumerPresentationActivityCondition> getConsumerPresentation(Long activityId, BigDecimal money) {
		return baseMapper.selectConsumerActivity(activityId,money);
	}
}
