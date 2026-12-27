package org.springblade.third.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.ApiResult;
import org.springblade.im.third.entity.UserPayRefundOrders;
import org.springblade.third.model.dto.PgPayQueryRefundDTO;
import org.springblade.third.model.dto.PgPayRefundDTO;

/**
 * <p>
 * 用户退款订单表 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
public interface UserPayRefundOrdersService extends IService<UserPayRefundOrders> {


    /**
     * 退款
     *
     * @param refundDTO
     * @return
     */
    ApiResult refund(PgPayRefundDTO refundDTO);

    /**
     * 查询退款订单
     *
     * @param dto
     * @return
     */
	ApiResult queryRefund(PgPayQueryRefundDTO dto);
}
