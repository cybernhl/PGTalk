package org.springblade.third.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.ApiResult;
import org.springblade.im.third.entity.GameRechargeRecord;
import org.springblade.third.model.dto.ThirdGameRechargeDTO;

import java.math.BigDecimal;

/**
 * <p>
 * 游戏充值记录表 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-31
 */
public interface GameRechargeRecordService extends IService<GameRechargeRecord> {

    Long saveRechargeRecord(String description, Long userId, Long businessId, BigDecimal money, BigDecimal amount, BigDecimal realAmount, BigDecimal handlingFee, String mchId, String transactionId, String remark);

    ApiResult gameRecharge(ThirdGameRechargeDTO dto);
}
