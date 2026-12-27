package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.finance.service.TaxiTransactionCallbackRecordService;
import org.springblade.im.finance.entity.TaxiTransactionCallbackRecord;
import org.springblade.im.mapper.TaxiTransactionCallbackRecordMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-02-02
 */
@Service
public class TaxiTransactionCallbackRecordServiceImpl extends ServiceImpl<TaxiTransactionCallbackRecordMapper, TaxiTransactionCallbackRecord> implements TaxiTransactionCallbackRecordService {

    @Override
    public void saveCallbackRecord(String orderNo, String requestContent, String responseContent) {
        TaxiTransactionCallbackRecord taxiTransactionCallbackRecord = new TaxiTransactionCallbackRecord();
        taxiTransactionCallbackRecord.setOrderNo(orderNo);
        taxiTransactionCallbackRecord.setRequestContent(requestContent);
        taxiTransactionCallbackRecord.setResponseContent(responseContent);
        taxiTransactionCallbackRecord.setCreateTime(LocalDateTime.now());
        this.save(taxiTransactionCallbackRecord);
    }
}
