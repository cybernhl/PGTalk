package org.springblade.third.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.im.finance.dto.PayAnalyzeDataDTO;
import org.springblade.im.finance.dto.PayOrderDTO;
import org.springblade.third.model.dto.PgPayOrderDTO;
import org.springblade.third.model.dto.PgPayQueryOrderDTO;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * <p>
 * 用户支付订单表 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
public interface UserPayOrdersService extends IService<UserPayOrders> {

    /**
     * 通过商户订单号查询
     *
     * @param outTradeNo
     * @param mchId
     * @return
     */
    UserPayOrders getPayOrderByOutTradeNo(String outTradeNo, String mchId);

    /**
     * 通过支付订单号查询
     *
     * @param transactionId
     * @param mchId
     * @return
     */
    UserPayOrders getPayOrderByTransactionId(String transactionId, String mchId);

    /**
     * 生成订单
     *
     * @param payOrderDTO
     * @return
     */
    ApiResult buildOrder(PgPayOrderDTO payOrderDTO);

    /**
     * 解析数据
     *
     * @param dto
     * @return
     */
    Result analyzeData(PayAnalyzeDataDTO dto);

    /**
     * 支付
     * @param dto
     * @return
     */
	Result payOrder(PayOrderDTO dto);

    void paySuccess(Long userId, UserPayOrders userPayOrders, DiscountActivityPayBO discountActivityPayBO, LocalDateTime now);

    void processCallback(Integer code, String msg, String orderNo);

	Map<String,Object> pgPaySuccess(UserPayOrders userPayOrders);

	/**
     * 查询订单号
     *
     * @param dto
     * @return
     */
    ApiResult queryOrder(PgPayQueryOrderDTO dto);

    /**
     * 关闭订单
     *
     * @param dto
     * @return
     */
    ApiResult closeOrder(PgPayQueryOrderDTO dto);
}
