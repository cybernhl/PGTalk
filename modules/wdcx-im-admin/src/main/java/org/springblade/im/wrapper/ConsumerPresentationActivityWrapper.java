package org.springblade.im.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.im.activity.entity.ConsumerPresentationActivity;
import org.springblade.im.activity.vo.ConsumerPresentationActivityVO;

import java.util.Objects;

public class ConsumerPresentationActivityWrapper extends BaseEntityWrapper<ConsumerPresentationActivity, ConsumerPresentationActivityVO> {

	public static ConsumerPresentationActivityWrapper build() {
		return new ConsumerPresentationActivityWrapper();
	}

	/**
	 * 单个实体类包装
	 *
	 * @param entity 实体类
	 * @return V
	 */
	@Override
	public ConsumerPresentationActivityVO entityVO(ConsumerPresentationActivity entity) {
		ConsumerPresentationActivityVO activityVO = Objects.requireNonNull(BeanUtil.copy(entity, ConsumerPresentationActivityVO.class));
		return activityVO;
	}
}
