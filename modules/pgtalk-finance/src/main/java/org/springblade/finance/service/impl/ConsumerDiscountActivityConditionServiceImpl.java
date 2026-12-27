package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.finance.service.ConsumerDiscountActivityConditionService;
import org.springblade.im.finance.entity.ConsumerDiscountActivityCondition;
import org.springblade.im.mapper.ConsumerDiscountActivityConditionMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 消费优惠活动条件 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-29
 */
@Service
public class ConsumerDiscountActivityConditionServiceImpl extends ServiceImpl<ConsumerDiscountActivityConditionMapper, ConsumerDiscountActivityCondition> implements ConsumerDiscountActivityConditionService {
    /**
     * 获取优惠条件
     * @return
     */
    @Override
    public List<ConsumerDiscountActivityCondition> getDiscountCondition(Long activityId, Integer targetType, Integer discountType, BigDecimal amount) {
        return baseMapper.selectDiscountCondition(activityId,targetType,discountType,amount);
    }

    @Override
    public List<ConsumerDiscountActivityCondition> getDiscountCondition(Long activityId, Integer targetType, Integer discountType) {
        return baseMapper.selectDiscountCondition(activityId,targetType,discountType,null);
    }
}
