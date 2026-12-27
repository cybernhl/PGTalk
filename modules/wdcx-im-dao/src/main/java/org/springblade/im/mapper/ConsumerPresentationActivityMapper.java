package org.springblade.im.mapper;



import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.ConsumerPresentationActivity;
import org.springblade.im.activity.vo.ConsumerPresentationActivityVO;

import java.util.List;

/**
 * 消費滿贈活動
 *
 */
public interface ConsumerPresentationActivityMapper extends BaseMapper<ConsumerPresentationActivity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @return
	 */
	List<ConsumerPresentationActivityVO> selectConsumerPresentationActivityPage(IPage page, ConsumerPresentationActivityVO consumerPresentationActivity);

	List<ConsumerPresentationActivity> selectConsumerPresentationActivity(@Param("merchantStr") String merchantStr);

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param
	 * @return
	 */
	List<ConsumerPresentationActivityVO> selectConsumerPresentationPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<ConsumerPresentationActivity> wrapper);
}
