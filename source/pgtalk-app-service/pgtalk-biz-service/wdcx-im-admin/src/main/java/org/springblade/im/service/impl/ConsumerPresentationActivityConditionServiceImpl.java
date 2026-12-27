package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.activity.entity.ConsumerPresentationActivityCondition;
import org.springblade.im.activity.vo.ConsumerPresentationActivityConditionVO;
import org.springblade.im.mapper.ConsumerPresentationActivityConditionMapper;
import org.springblade.im.service.IConsumerPresentationActivityConditionService;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ConsumerPresentationActivityConditionServiceImpl extends ServiceImpl<ConsumerPresentationActivityConditionMapper, ConsumerPresentationActivityCondition> implements IConsumerPresentationActivityConditionService {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param presentationCondition
	 * @return
	 */
	@Override
	public IPage<ConsumerPresentationActivityConditionVO> selectConsumerPresentationActivityConditionPage(IPage<ConsumerPresentationActivityConditionVO> page, ConsumerPresentationActivityConditionVO presentationCondition) {
		return page.setRecords(baseMapper.selectConsumerPresentationActivityConditionPage(page, presentationCondition));
	}

	/**
	 * 消費贈送條件条件
	 *
	 * @param activityId
	 * @return
	 */
	@Override
	public List<ConsumerPresentationActivityCondition> getListByActivityId(Long activityId) {
		return this.lambdaQuery().eq(ConsumerPresentationActivityCondition::getActivityId, activityId).list();
	}
}
