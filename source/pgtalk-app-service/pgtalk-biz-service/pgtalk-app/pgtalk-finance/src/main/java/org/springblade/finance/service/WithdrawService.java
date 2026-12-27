package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.dto.OrderDTO;
import org.springblade.im.finance.entity.Withdraw;

/**
 * <p>
 * 提现记录 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface WithdrawService extends IService<Withdraw> {

    /**
     * 提现列表
     *
     * @param userId
     * @param payType
     * @param pageNo
     * @return
     */
	Result<PgPage<Withdraw>> getWithdrawList(long userId, int payType, int pageNo);

    /**
     * 提现
     * @param dto
     * @return
     */
    Result withdraw(OrderDTO dto);

}
