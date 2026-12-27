package org.springblade.third.service;

import org.springblade.common.utils.Result;
import org.springblade.third.model.taxi.dto.CallOrderDTO;
import org.springblade.third.model.taxi.dto.OrderOperateDTO;
import org.springblade.third.model.taxi.dto.TaxiExEstimatedFareDTO;
import org.springblade.third.model.taxi.dto.TaxiYellowEstimatedFareDTO;
import org.springblade.third.model.taxi.vo.TaxiExEstimatedResultVO;

import java.util.List;
import java.util.Map;

public interface CallTaxiService {

    String getAccessToken(Long userId);

    /**
	 * 授權
	 * @param userId
	 * @return
	 */
	Result authorize(Long userId);

	/**
	 * 獲取服務區域
	 * @param userId
	 * @param srvType
	 * @return
	 */
	Result<List<String>> getServiceArea(Long userId, Integer srvType);

	/**
	 * 小黃車估價
	 * @param userId
	 * @param taxiEstimatedFareDTO
	 * @return
	 */
	Result<Map<String, Object>> getYellowTaxiEstimatedFare(Long userId, TaxiYellowEstimatedFareDTO taxiEstimatedFareDTO);

	/**
	 * 多元估價
	 * @param userId
	 * @param taxiEstimatedFareDTO
	 * @return
	 */
	Result<TaxiExEstimatedResultVO> getExTaxiEstimatedFare(Long userId, TaxiExEstimatedFareDTO taxiEstimatedFareDTO);

	/**
	 * 呼叫小黃車
	 * @param userId
	 * @param order
	 * @return
	 */
	Result callYellowTaxi(Long userId, CallOrderDTO order);

	/**
	 * 訂單取消
	 * @param userId
	 * @param dto
	 * @return
	 */
    Result cancelOrder(Long userId, OrderOperateDTO dto);

	Result isNotInCar(Long userId, OrderOperateDTO dto);

	boolean updateDispatchQuery(Long userId);

	Map<String,String> getCityId();
}
