package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.UserPrizeExchangeRecord;
import org.springblade.activity.model.dto.UserPrizeExchangeDTO;

import java.util.Map;

/**
 * <p>
 * 用户奖品兌換记录 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface UserPrizeExchangeRecordService extends IService<UserPrizeExchangeRecord> {

    Result<PgPage<Map<String,Object>>> getExchangeRecord(Long userId, Integer status, Integer pageNo);

    Result exchange(UserPrizeExchangeDTO exchangeRecord);

}
