package org.springblade.third.service;

import org.springblade.common.utils.Result;
import org.springblade.third.model.lalamove.dto.LalaMoveOrderDTO;
import org.springblade.third.model.lalamove.dto.LalaMoveQuotationsDTO;
import org.springblade.third.model.lalamove.vo.LalaMoveDriverLocationVO;
import org.springblade.third.model.lalamove.vo.LalaMoveDriverVO;
import org.springblade.third.model.lalamove.vo.LalaMoveOrderVO;
import org.springblade.third.model.lalamove.vo.LalaMoveQuotationVO;

import java.util.Map;

public interface LalaMoveApiService {
	/**
	 * 报价
	 *
	 * @param market
	 * @param dto
	 * @return
	 */
	Result<LalaMoveQuotationVO> quotations(String market, LalaMoveQuotationsDTO dto);

	/**
	 * 下单
	 *
	 * @param market
	 * @param dto
	 * @return
	 */
	Result<LalaMoveQuotationVO> orders(String market, LalaMoveOrderDTO dto);

	/**
	 * 加小费
	 *
	 * @param market
	 * @param orderId
	 * @param tips
	 * @return
	 */
	Result tips(String market, String orderId, Integer tips);

	/**
	 * 取消订单
	 *
	 * @param market
	 * @param orderId
	 * @return
	 */
	Result cancel(String market, String orderId);

	/**
	 * 订单详情
	 *
	 * @param market
	 * @param orderId
	 * @return
	 */
	Result<LalaMoveOrderVO> orderDetail(String market, String orderId);

	/**
	 * 司机详情
	 *
	 * @param market
	 * @param orderId
	 * @param driverId
	 * @return
	 */
	Result<LalaMoveDriverVO> driverDetail(String market, String orderId, String driverId);

	/**
	 * 司机定位
	 *
	 * @param market
	 * @param orderId
	 * @param driverId
	 * @return
	 */
	Result<LalaMoveDriverLocationVO> driverLocation(String market, String orderId, String driverId);

	Result notify(Map<String, Object> params);
}
