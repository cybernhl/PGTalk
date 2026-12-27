package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.entity.TransformAa;
import org.springblade.im.user.entity.ImUser;

import java.math.BigDecimal;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface TransformAaService extends IService<TransformAa> {

    /**
     * aa收款
     * @param userId
     * @param destType
     * @param destId
     * @param msg
     * @param totalAmount
     * @param counts
     * @return
     */
    Result aaTrans(long userId, int destType, long destId, String msg, BigDecimal totalAmount, int counts);

    /**
     * aa收款支付
     *
     * @param user
     * @param destId
     * @param transId
     * @param payPwd
     * @return
     */
    Result aaTransPay(ImUser user, long destId, long transId, String payPwd);

    /**
     * aa收款详情
     * @param userId
     * @param transId
     * @return
     */
    Result aaTransDetail(long userId, long transId);

    void aaTransReturnThread();
}
