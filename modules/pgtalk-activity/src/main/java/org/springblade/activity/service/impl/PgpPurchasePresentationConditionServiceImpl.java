package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.service.PgpPurchasePresentationConditionService;
import org.springblade.im.activity.entity.PgpPurchasePresentationCondition;
import org.springblade.im.mapper.PgpPurchasePresentationConditionMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 購滿PGP贈送活動條件  實現類
 */
@Service
public class PgpPurchasePresentationConditionServiceImpl extends ServiceImpl<PgpPurchasePresentationConditionMapper, PgpPurchasePresentationCondition> implements PgpPurchasePresentationConditionService {
	/**
	 * 獲取贈送條件
	 * @param activityId   活動ID
	 * @param money
	 */
	@Override
	public List<PgpPurchasePresentationCondition> getPresentationCondition(Long activityId, BigDecimal money) {
		return baseMapper.selectPresentationCondition(activityId,money);
	}

	/**
	 * 獲取獎勵等級
	 *
	 * @param activityId
	 * @param money
	 * @return
	 */
	@Override
	public List<PgpPurchasePresentationCondition> getMaxPresentationCondition(Long activityId, BigDecimal money) {
		return baseMapper.selectMaxPresentationCondition(activityId,money);
	}
}
