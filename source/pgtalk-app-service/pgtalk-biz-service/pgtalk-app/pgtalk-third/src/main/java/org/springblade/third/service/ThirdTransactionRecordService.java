package org.springblade.third.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.ApiResult;
import org.springblade.im.third.entity.ThirdTransactionRecord;
import org.springblade.third.model.dto.ThirdTransactionDTO;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 第三方交易记录 服务类
 * </p>
 *
 * @author azx
 * @since 2021-04-09
 */
public interface ThirdTransactionRecordService extends IService<ThirdTransactionRecord> {

    @Transactional(rollbackFor = Exception.class)
	ApiResult thirdTransaction(ThirdTransactionDTO dto);
}
