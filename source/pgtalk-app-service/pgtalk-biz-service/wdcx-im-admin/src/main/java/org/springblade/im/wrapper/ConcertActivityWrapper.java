package org.springblade.im.wrapper;


import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.vo.ConcertActivityVO;

import java.util.Objects;

/**
 * 活动包装类,返回视图层所需的字段
 *
 */
public class ConcertActivityWrapper extends BaseEntityWrapper<ConcertActivity, ConcertActivityVO> {

	public static ConcertActivityWrapper build() {
		return new ConcertActivityWrapper();
	}

	/**
	 * 单个实体类包装
	 *
	 * @param entity 实体类
	 * @return V
	 */
	@Override
	public ConcertActivityVO entityVO(ConcertActivity entity) {
		ConcertActivityVO schoolConcertActivityVO = Objects.requireNonNull(BeanUtil.copy(entity, ConcertActivityVO.class));
		return schoolConcertActivityVO;
	}
}
