package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.ConsumerPresentationActivityCondition;
import org.springblade.im.activity.vo.ConsumerPresentationActivityConditionVO;

import java.util.List;


/**
 * 消费贈送活动条件 服务类
 *
 * @author BladeX
 * @since 2020-12-09
 */
public interface IConsumerPresentationActivityConditionService extends IService<ConsumerPresentationActivityCondition> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param presentationCondition
	 * @return
	 */
	IPage<ConsumerPresentationActivityConditionVO> selectConsumerPresentationActivityConditionPage(IPage<ConsumerPresentationActivityConditionVO> page, ConsumerPresentationActivityConditionVO presentationCondition);

	/**
	 * 消費贈送條件条件
	 * @param activityId
	 * @return
	 */
	List<ConsumerPresentationActivityCondition> getListByActivityId(Long activityId);
}
