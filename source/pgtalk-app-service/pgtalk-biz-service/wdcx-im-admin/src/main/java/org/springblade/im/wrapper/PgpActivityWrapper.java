package org.springblade.im.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.activity.vo.ActivityVO;
import org.springblade.im.activity.vo.PgpPurchasePresentationVO;

import java.util.Objects;

/**
 * 購點贈送活动包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2020-04-27
 */
public class PgpActivityWrapper extends BaseEntityWrapper<PgpPurchasePresentation, PgpPurchasePresentationVO> {


	public static PgpActivityWrapper build() {
		return new PgpActivityWrapper();
	}
	/**
	 * 单个实体类包装
	 *
	 * @param entity 实体类
	 * @return V
	 */
	@Override
	public PgpPurchasePresentationVO entityVO(PgpPurchasePresentation entity) {

		PgpPurchasePresentationVO presentationVO = Objects.requireNonNull(BeanUtil.copy(entity, PgpPurchasePresentationVO.class));
		return presentationVO;
	}
}
