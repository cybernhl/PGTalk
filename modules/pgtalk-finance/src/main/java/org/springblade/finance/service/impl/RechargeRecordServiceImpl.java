package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.springblade.im.finance.entity.RechargeRecord;
import org.springblade.im.mapper.RechargeRecordMapper;
import org.springblade.finance.service.RechargeRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * <p>
 * 充值记录表 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
@AllArgsConstructor
public class RechargeRecordServiceImpl extends ServiceImpl<RechargeRecordMapper, RechargeRecord> implements RechargeRecordService {

    @Override
    public BigDecimal sumRechargePgTotal(Long userId, Long startTime, Long endTime) {
        return baseMapper.sumRechargePgTotal(userId,startTime,endTime);
    }

    @Override
    public BigDecimal sumRechargePgTotal(Long userId) {
        return baseMapper.sumRechargePgTotal(userId,null,null);
    }

}
