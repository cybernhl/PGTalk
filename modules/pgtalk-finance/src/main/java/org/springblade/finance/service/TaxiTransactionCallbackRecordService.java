package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.finance.entity.TaxiTransactionCallbackRecord;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2021-02-02
 */
public interface TaxiTransactionCallbackRecordService extends IService<TaxiTransactionCallbackRecord> {

    void saveCallbackRecord(String orderNo, String requestContent, String responseContent);
}
