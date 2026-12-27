package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.finance.service.IDiamondPurchaseProductService;
import org.springblade.im.finance.entity.DiamondPurchaseProduct;
import org.springblade.im.mapper.DiamondPurchaseProductMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Tyd
 * @date 2021/06/22 18:01
 */
@Service
public class DiamondPurchaseProductServiceImpl extends ServiceImpl<DiamondPurchaseProductMapper, DiamondPurchaseProduct> implements IDiamondPurchaseProductService {

	@Override
	public List<DiamondPurchaseProduct> getProducerList(Integer appType, Long activityId) {
		return this.lambdaQuery().eq(DiamondPurchaseProduct::getAppType, appType)
			.eq(DiamondPurchaseProduct::getStatus, IsEnable.enabled.getCode())
			.eq(DiamondPurchaseProduct::getActivityId, activityId)
			.orderByAsc(DiamondPurchaseProduct::getBuyCount, DiamondPurchaseProduct::getSendCount)
			.list();
	}

	@Override
	public DiamondPurchaseProduct getByProductId (String productId) {
		DiamondPurchaseProduct diamondPurchaseProduct = new DiamondPurchaseProduct();
		diamondPurchaseProduct.setProductId(productId);
		return getOne(new QueryWrapper<>(diamondPurchaseProduct));
	}
}
