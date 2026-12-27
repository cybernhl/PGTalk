package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.finance.entity.MohistRecord;

import java.math.BigDecimal;

/**
 * <p>
 * 墨攻记录 服务类
 * </p>
 *
 * @author azx
 * @since 2021-04-09
 */
public interface MohistRecordService extends IService<MohistRecord> {

    void saveMohistRecord(Long userId, String transactionId, BigDecimal amount, Integer tradeType, String method, Integer status, String statusDesc);

}
