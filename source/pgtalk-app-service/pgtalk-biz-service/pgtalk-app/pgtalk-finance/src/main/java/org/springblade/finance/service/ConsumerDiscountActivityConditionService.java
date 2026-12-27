package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.finance.entity.ConsumerDiscountActivityCondition;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 消费优惠活动条件 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-29
 */
public interface ConsumerDiscountActivityConditionService extends IService<ConsumerDiscountActivityCondition> {

    List<ConsumerDiscountActivityCondition> getDiscountCondition(Long activityId, Integer targetType, Integer discountType, BigDecimal amount);

    List<ConsumerDiscountActivityCondition> getDiscountCondition(Long activityId, Integer targetType, Integer discountType);
}
