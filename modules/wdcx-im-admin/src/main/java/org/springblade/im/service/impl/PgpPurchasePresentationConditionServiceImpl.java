package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.activity.entity.PgpPurchasePresentationCondition;
import org.springblade.im.activity.vo.PgpPurchasePresentationConditionVO;
import org.springblade.im.mapper.PgpPurchasePresentationConditionMapper;
import org.springblade.im.service.IPgpPurchasePresentationConditionService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;


/**
 * 購買pgp滿送條件
 */
@Service
public class PgpPurchasePresentationConditionServiceImpl extends ServiceImpl<PgpPurchasePresentationConditionMapper, PgpPurchasePresentationCondition> implements IPgpPurchasePresentationConditionService {
	@Override
	public IPage<PgpPurchasePresentationConditionVO> selectPgpPurchasePresentationConditionPage(IPage<PgpPurchasePresentationConditionVO> page, PgpPurchasePresentationConditionVO pgpPurchasePresentationConditionVO) {
		return page.setRecords(baseMapper.selectPgpPurchasePresentationConditionPage(page, pgpPurchasePresentationConditionVO));
	}


	/**
	 * 优惠活动条件
	 *
	 * @param activityId
	 * @return
	 */
	@Override
	public List<PgpPurchasePresentationCondition> getListByActivityId(Long activityId) {
		return this.lambdaQuery().eq(PgpPurchasePresentationCondition::getActivityId, activityId).list();
	}

}
