package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.dto.DiscountDealsTransactionDTO;
import org.springblade.im.finance.entity.Transform;
import org.springblade.im.user.entity.ImUser;

import java.math.BigDecimal;

public interface TransformService extends IService<Transform> {
    /**
     * 收款码
     *
     * @param user
     * @param amount
     * @return
     */
    Result createReceipt(ImUser user, BigDecimal amount);

    /**
     * 付款码
     *
     * @param user
     * @param amount
     * @return
     */
    Result createPayment(ImUser user, BigDecimal amount);

    /**
     * 创建转账
     * @param user
     * @param msg
     * @param amount
     * @param destId
     * @param payPwd
     * @param groupId
     * @return
     */
    Result createTransfer(ImUser user, String msg, BigDecimal amount, long destId, String payPwd, long groupId);

    /**
     * 创建转账
     * @param user
     * @param msg
     * @param amount
     * @param destId
     * @param payPwd
     * @param groupId
     * @return
     */
    Result createTransferNew(ImUser user, String msg, BigDecimal amount, long destId, String payPwd, long groupId, String version);

    /**
     * 确认转账
     * @param userId
     * @param transId
     * @param version
     * @return
     */
    Result confirmTransfer(Long userId, long transId, String version);


    void updateCheckAndReturnTrans();

    Result qrCodeTransfer(ImUser user, long destId, String payPwd, BigDecimal amount,Integer usePt, String couponId);

	R discountDeals(DiscountDealsTransactionDTO dto);
}
