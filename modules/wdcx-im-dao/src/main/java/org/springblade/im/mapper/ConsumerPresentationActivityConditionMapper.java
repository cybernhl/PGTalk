package org.springblade.im.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.ConsumerPresentationActivityCondition;
import org.springblade.im.activity.vo.ConsumerPresentationActivityConditionVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 消費贈送活動條件
 *
 */
public interface ConsumerPresentationActivityConditionMapper extends BaseMapper<ConsumerPresentationActivityCondition> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param presentationCondition
	 * @return
	 */
	List<ConsumerPresentationActivityConditionVO> selectConsumerPresentationActivityConditionPage(IPage page, ConsumerPresentationActivityConditionVO presentationCondition);

	List<ConsumerPresentationActivityCondition> selectConsumerActivity(@Param("activityId") Long activityId, @Param("money") BigDecimal money);

}
