package org.springblade.im.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.im.activity.entity.PgpPresentationRecord;
import org.springblade.im.activity.vo.PgpPresentationRecordVO;

import java.util.List;
import java.util.Objects;

/**
 * 購點贈送活动抽奖记录包装类,返回视图层所需的字段
 *
 * @author BladeX
 *
 */
public class PgpActivityRecordWrapper extends BaseEntityWrapper<PgpPresentationRecord, PgpPresentationRecordVO> {

	public static PgpActivityRecordWrapper build() {
		return new PgpActivityRecordWrapper();
	}

	/**
	 * 单个实体类包装
	 *
	 * @param entity 实体类
	 * @return V
	 */
	@Override
	public PgpPresentationRecordVO entityVO(PgpPresentationRecord entity) {
		PgpPresentationRecordVO presentationRecordVO = Objects.requireNonNull(BeanUtil.copy(entity, PgpPresentationRecordVO.class));
		return presentationRecordVO;
	}
}
