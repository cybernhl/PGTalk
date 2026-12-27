package org.springblade.im.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.PgpPurchasePresentationCondition;
import org.springblade.im.activity.vo.PgpPurchasePresentationConditionVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 購滿PGP滿送條件
 */
public interface IPgpPurchasePresentationConditionService extends IService<PgpPurchasePresentationCondition> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param pgpPurchasePresentationConditionVO
	 * @return
	 */
	IPage<PgpPurchasePresentationConditionVO> selectPgpPurchasePresentationConditionPage(IPage<PgpPurchasePresentationConditionVO> page, PgpPurchasePresentationConditionVO pgpPurchasePresentationConditionVO);

	/**
	 * 优惠活动条件
	 * @param activityId
	 * @return
	 */
	List<PgpPurchasePresentationCondition> getListByActivityId(Long activityId);

}
