package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.finance.entity.DiamondPurchaseProduct;

import java.util.List;

public interface IDiamondPurchaseProductService extends IService<DiamondPurchaseProduct> {

	List<DiamondPurchaseProduct> getProducerList(Integer appType, Long activityId);

	DiamondPurchaseProduct getByProductId(String productId);
}
