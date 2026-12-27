package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.finance.entity.TransformAaRecord;
import org.springblade.im.mapper.TransformAaRecordMapper;
import org.springblade.finance.service.TransformAaRecordService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class TransformAaRecordServiceImpl extends ServiceImpl<TransformAaRecordMapper, TransformAaRecord> implements TransformAaRecordService {

    @Override
    public TransformAaRecord getTransformAaRecord(Long userId, Long destId) {
        return this.lambdaQuery().eq(TransformAaRecord::getUserId, userId).eq(TransformAaRecord::getDestId, destId).one();
    }

    @Override
    public List<Map<String,Object>> transformAaRecordDetail(Long transId) {
        return baseMapper.transformAaRecordDetail(transId);
    }
}
