package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.finance.service.MohistRecordService;
import org.springblade.im.finance.entity.MohistRecord;
import org.springblade.im.mapper.MohistRecordMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * <p>
 * 墨攻记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-04-09
 */
@Service
public class MohistRecordServiceImpl extends ServiceImpl<MohistRecordMapper, MohistRecord> implements MohistRecordService {

    /**
     * 保存记录
     * @param userId
     * @param transactionId
     * @param amount
     * @param tradeType
     * @param status
     * @param statusDesc
     */
    @Override
    public void saveMohistRecord(Long userId, String transactionId, BigDecimal amount, Integer tradeType, String method, Integer status, String statusDesc) {
        MohistRecord mohistRecord = new MohistRecord();
        mohistRecord.setUserId(userId);
        mohistRecord.setTransactionId(transactionId);
        mohistRecord.setTradeType(tradeType);
        mohistRecord.setAmount(amount);
        mohistRecord.setMethod(method);
        mohistRecord.setStatus(status);
        mohistRecord.setStatusDesc(statusDesc);
        mohistRecord.setCreateTime(DateUtil.now());
        mohistRecord.setUpdateTime(DateUtil.now());
        this.save(mohistRecord);
    }

}
