package org.springblade.third.service;

import org.springblade.third.model.taxi.dto.CallOrderDTO;
import org.springblade.third.model.taxi.dto.ExTaxiCallOrder;
import org.springblade.third.model.taxi.dto.TaxiExEstimatedFareDTO;
import org.springblade.third.model.taxi.dto.TaxiYellowEstimatedFareDTO;
import org.springblade.third.model.taxi.vo.*;

public interface CallTaxiApiService {
	/**
	 * 授權
	 *
	 * @param userId
	 * @return
	 */
	TaxiAuthResultVO dispatchAuth(Long userId);

	/**
	 * 系統參數設置
	 *
	 * @param userId
	 * @param accessToken
	 * @return
	 */
	TaxiParamResultVO systemSetting(Long userId, String accessToken);

	/**
	 * 獲取服務區域
	 *
	 * @param userId
	 * @param srvType
	 * @param accessToken
	 * @return
	 */
	TaxiOrderSrvListResultVO getOrderSrvList(Long userId, Integer srvType, String accessToken);

	/**
	 * 小黃車估價
	 *
	 * @param userId
	 * @param accessToken
	 * @param taxiEstimatedFareDTO
	 * @return
	 */
	TaxiYellowEstimatedResultVO getYellowTaxiEstimatedFare(Long userId, String accessToken, TaxiYellowEstimatedFareDTO taxiEstimatedFareDTO);

	/**
	 * 多元計程車估價
	 *
	 * @param userId
	 * @param accessToken
	 * @param taxiEstimatedFareDTO
	 * @return
	 */
	TaxiExEstimatedResultVO getExTaxiEstimatedFare(Long userId, String accessToken, TaxiExEstimatedFareDTO taxiEstimatedFareDTO);

	/**
	 * 訂單查詢
	 *
	 * @param userId
	 * @param accessToken
	 * @return
	 */
    TaxiVehiclesResultVO dispatchQuery(Long userId, String accessToken);

    /**
	 * 呼叫小黃車
	 *
	 * @param userId
	 * @param accessToken
	 * @param order
	 * @return
	 */
	TaxiOrderResultVO dispatchOrder(Long userId, String accessToken, CallOrderDTO order);

	/**
	 * 呼叫多元計程車
	 *
	 * @param userId
	 * @param accessToken
	 * @param order
	 * @return
	 */
	TaxiOrderResultVO dispatchOrderEx(Long userId, String accessToken, ExTaxiCallOrder order);

	/**
	 * 訂單取消
	 *
	 * @param userId
	 * @param accessToken
	 * @param jobId
	 * @param cause
	 * @return
	 */
	TaxiCancelOrderResultVO dispatchCancel(Long userId, String accessToken, String jobId, String cause);

	TaxiResultVO isCustGetIn(Long userId, String accessToken, String jobId, String carNo, boolean getIn);
}
