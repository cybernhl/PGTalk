package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.live.dto.LiveCashWithdrawalDTO;
import org.springblade.im.live.entity.LiveWithdraw;
import org.springblade.im.live.vo.LiveWithdrawListVO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.LiveWithdrawDTO;
import org.springblade.live.model.dto.LiveWithdrawSearchDTO;

/**
 * <p>
 * 直播提现 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-19
 */
public interface LiveWithdrawService extends IService<LiveWithdraw> {

    Result withdraw(ImUser user, LiveWithdrawDTO dto);

    Result liveIncome(Long userId, Integer withdrawType, Integer currencyType);

    Result<PgPage<LiveWithdrawListVO>> getLiveWithdrawList(Long userId, LiveWithdrawSearchDTO dto);
}
