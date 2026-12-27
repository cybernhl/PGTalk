package org.springblade.finance.service;


import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.finance.entity.TransformAaRecord;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface TransformAaRecordService extends IService<TransformAaRecord> {

    /**
     * 获取aa记录
     * @param userId
     * @param destId
     * @return
     */
    TransformAaRecord getTransformAaRecord(Long userId, Long destId);

    /**
     * 获取aa记录详情
     * @param transId
     * @return
     */
    List<Map<String,Object>> transformAaRecordDetail(Long transId);
}
