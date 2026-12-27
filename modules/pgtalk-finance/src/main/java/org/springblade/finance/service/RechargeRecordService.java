package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.finance.entity.RechargeRecord;

import java.math.BigDecimal;

/**
 * <p>
 * 充值记录表 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface RechargeRecordService extends IService<RechargeRecord> {

    /**
     * 統計充值總數 jz hk
     * @param userId
     * @param startTime
     * @param endTime
     * @return
     */
    BigDecimal sumRechargePgTotal(Long userId, Long startTime, Long endTime);

    BigDecimal sumRechargePgTotal(Long userId);
}
