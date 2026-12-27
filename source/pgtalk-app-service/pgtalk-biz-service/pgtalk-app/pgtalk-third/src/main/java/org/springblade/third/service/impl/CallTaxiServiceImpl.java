package org.springblade.third.service.impl;

import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.third.entity.CallTaxiRecord;
import org.springblade.system.cache.DictCache;
import org.springblade.system.entity.Dict;
import org.springblade.third.cache.TaxiCacheManager;
import org.springblade.third.model.enums.TraState;
import org.springblade.third.model.taxi.dto.CallOrderDTO;
import org.springblade.third.model.taxi.dto.OrderOperateDTO;
import org.springblade.third.model.taxi.dto.TaxiExEstimatedFareDTO;
import org.springblade.third.model.taxi.dto.TaxiYellowEstimatedFareDTO;
import org.springblade.third.model.taxi.vo.*;
import org.springblade.third.sender.FanoutSender;
import org.springblade.third.service.CallTaxiApiService;
import org.springblade.third.service.CallTaxiService;
import org.springblade.third.service.ICallTaxiRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 叫車服務
 *
 * @author Tyd
 * @date 2021/12/08 15:43
 */
@Slf4j
@Service
public class CallTaxiServiceImpl implements CallTaxiService {

	@Autowired
	private TaxiCacheManager taxiCacheManager;

	@Autowired
	private CallTaxiApiService callTaxiApiService;

	@Autowired
	private ICallTaxiRecordService callTaxiRecordService;

	@Autowired
	private FanoutSender fanoutSender;

	@Override
	public String getAccessToken(Long userId) {
		String accessToken = taxiCacheManager.getAccessToken(userId);
		if (Func.isNotBlank(accessToken)) {
			return accessToken;
		}
		TaxiAuthResultVO taxiAuthResultVO = callTaxiApiService.dispatchAuth(userId);
		if (!taxiAuthResultVO.isSuccess()) {
			log.error("{}叫車服務授權失敗：{}", userId, taxiAuthResultVO.getMsg());
			return StringPool.EMPTY;
		}
		taxiCacheManager.addAccessToken(userId, taxiAuthResultVO.getAccessToken(), new Date(taxiAuthResultVO.getExpiredUTCT()));
		return taxiAuthResultVO.getAccessToken();
	}

	@Override
	public Result authorize(Long userId) {
		String accessToken = taxiCacheManager.getAccessToken(userId);
		if (Func.isNotBlank(accessToken)) {
			return Result.status(true);
		}
		TaxiAuthResultVO taxiAuthResultVO = callTaxiApiService.dispatchAuth(userId);
		if (!taxiAuthResultVO.isSuccess()) {
			log.error("{}叫車服務授權失敗：{}", userId, taxiAuthResultVO.getMsg());
			return Result.fail(TipConstant.UN_AUTHORIZED);
		}
		taxiCacheManager.addAccessToken(userId, taxiAuthResultVO.getAccessToken(), new Date(taxiAuthResultVO.getExpiredUTCT()));
		return Result.status(true);
	}

	@Override
	public Result<List<String>> getServiceArea(Long userId, Integer srvType) {
		List<String> serviceArea = taxiCacheManager.getServiceArea(srvType);
		if (Func.isNotEmpty(serviceArea)) {
			return Result.data(serviceArea);
		}
		String accessToken = getAccessToken(userId);
		if (Func.isBlank(accessToken)) {
			return Result.fail(TipConstant.UN_AUTHORIZED);
		}
		TaxiOrderSrvListResultVO orderSrvList = callTaxiApiService.getOrderSrvList(userId, srvType, accessToken);
		if (Func.isEmpty(orderSrvList)) {
			return Result.createFail(TipConstant.ERROR);
		}
		List<String> areaList = orderSrvList.getData().stream().map(TaxiOrderSrvListResultVO.Data::getValue).collect(Collectors.toList());
		taxiCacheManager.cacheServiceArea(srvType, areaList);
		return Result.data(areaList);
	}

	@Override
	public Result<Map<String, Object>> getYellowTaxiEstimatedFare(Long userId, TaxiYellowEstimatedFareDTO taxiEstimatedFareDTO) {
		String accessToken = getAccessToken(userId);
		if (Func.isBlank(accessToken)) {
			return Result.fail(TipConstant.UN_AUTHORIZED);
		}
		TaxiYellowEstimatedResultVO yellowTaxiEstimatedFare = callTaxiApiService.getYellowTaxiEstimatedFare(userId, accessToken, taxiEstimatedFareDTO);
		if (Func.isEmpty(yellowTaxiEstimatedFare)) {
			return Result.createFail(TipConstant.ERROR);
		}
		TaxiYellowEstimatedResultVO.Data data = yellowTaxiEstimatedFare.getData();
		int fareA = data.getFareA();
		int fareB = data.getFareB();
		String estimatedCost = "NT$";
		if (fareA == fareB) {
			estimatedCost = estimatedCost + fareA;
		} else {
			estimatedCost = estimatedCost + fareA + "-" + fareB;
		}
		Map<String, Object> result = Maps.newHashMap();
		result.put("estimatedCost", estimatedCost);
		result.put("distance", data.getDistance());
		result.put("duration", data.getDuration());
		return Result.data(result);
	}

	@Override
	public Result<TaxiExEstimatedResultVO> getExTaxiEstimatedFare(Long userId, TaxiExEstimatedFareDTO taxiEstimatedFareDTO) {
		String accessToken = getAccessToken(userId);
		if (Func.isBlank(accessToken)) {
			return Result.fail(TipConstant.UN_AUTHORIZED);
		}
		TaxiExEstimatedResultVO exTaxiEstimatedFare = callTaxiApiService.getExTaxiEstimatedFare(userId, accessToken, taxiEstimatedFareDTO);
		if (Func.isEmpty(exTaxiEstimatedFare)) {
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.data(exTaxiEstimatedFare);
	}

	@Override
	public Result<String> callYellowTaxi(Long userId, CallOrderDTO order) {
		String accessToken = getAccessToken(userId);
		if (Func.isBlank(accessToken)) {
			return Result.createFail(TipConstant.UN_AUTHORIZED);
		}
		boolean existUndoneCallTaxiOrder = callTaxiRecordService.existUndoneCallTaxiOrder(userId);
		if (existUndoneCallTaxiOrder) {
			return Result.createFail("還有未完成的訂單");
		}
		TaxiOrderResultVO taxiOrderResultVO = callTaxiApiService.dispatchOrder(userId, accessToken, order);
		if (!taxiOrderResultVO.isSuccess()) {
			return Result.createFail(taxiOrderResultVO.getMsg());
		}
		// 生成訂單
		buildOrder(userId, order, taxiOrderResultVO);
		TaxiOrderResultVO.Jobs jobs = taxiOrderResultVO.getJobs().get(0);
		fanoutSender.sendCallTaxiMsg(jobs.getOrderId(), taxiCacheManager.getTaxiSearchCar());
		return Result.data(jobs.getOrderId());
	}

	private void buildOrder(Long userId, CallOrderDTO order, TaxiOrderResultVO taxiOrderResultVO) {
		LocalDateTime now = LocalDateTime.now();
		TaxiOrderResultVO.Jobs jobs = taxiOrderResultVO.getJobs().get(0);
		CallTaxiRecord callTaxiRecord = new CallTaxiRecord();
		callTaxiRecord.setUserId(userId);
		callTaxiRecord.setOrderId(jobs.getOrderId());
		callTaxiRecord.setJobId(jobs.getJobId());
		callTaxiRecord.setCustName(order.getCustName());
		callTaxiRecord.setCustPhone(order.getCustPhone());
		callTaxiRecord.setCustTitle(order.getCustTitle());
		callTaxiRecord.setSrvType(order.getSvcType());
		callTaxiRecord.setAmount(order.getAmount());
		if (Func.isNotBlank(order.getBookTime())) {
			callTaxiRecord.setBookTime(DateUtils.parse(order.getBookTime(), DateUtil.PATTERN_DATETIME, LocalDateTime::from));
		}
		callTaxiRecord.setAddress(Func.toJson(order.getAddress()));
		if (Func.isNotEmpty(order.getTargetAddress())) {
			callTaxiRecord.setTargetAddress(Func.toJson(order.getTargetAddress()));
		}
		callTaxiRecord.setMemo(order.getMemo());
		callTaxiRecord.setPaidType(0);
		callTaxiRecord.setCarType(0);
		callTaxiRecord.setRate(1);
		callTaxiRecord.setTraState(TraState.搜車中.getTraState());
		callTaxiRecord.setCreateTime(now);
		callTaxiRecord.setUpdateTime(now);
		callTaxiRecordService.save(callTaxiRecord);
	}


	@Override
	@RedisLock(value = "UpdateCallTaxiStatusLock:", param = "#dto.orderId")
	public Result cancelOrder(Long userId, OrderOperateDTO dto) {
		CallTaxiRecord callTaxiOrder = callTaxiRecordService.getCallTaxiOrder(userId, dto.getOrderId());
		if (Func.isEmpty(callTaxiOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		String accessToken = getAccessToken(userId);
		if (Func.isBlank(accessToken)) {
			return Result.createFail(TipConstant.UN_AUTHORIZED);
		}
		TaxiCancelOrderResultVO taxiCancelOrderResultVO = callTaxiApiService.dispatchCancel(userId, accessToken, callTaxiOrder.getJobId(), dto.getCause());
		if (!taxiCancelOrderResultVO.isSuccess()) {
			log.error("用戶：{}, 訂單號：{}訂單取消失敗===={}", userId, dto.getOrderId(), taxiCancelOrderResultVO.getMsg());
			return Result.createFail(taxiCancelOrderResultVO.getMsg());
		}
		callTaxiOrder.setTraState(TraState.任務已取消.getTraState());
		callTaxiOrder.setUpdateTime(LocalDateTime.now());
		callTaxiRecordService.updateById(callTaxiOrder);
		return Result.createSimpleSuccess(TipConstant.CANCEL_SUCCESS);
	}

	@Override
	@RedisLock(value = "UpdateCallTaxiStatusLock:", param = "#order.orderId")
	public Result isNotInCar(Long userId, OrderOperateDTO order) {
		CallTaxiRecord callTaxiOrder = callTaxiRecordService.getCallTaxiOrder(userId, order.getOrderId());
		if (Func.isEmpty(callTaxiOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		String accessToken = getAccessToken(userId);
		if (Func.isBlank(accessToken)) {
			return Result.createFail(TipConstant.UN_AUTHORIZED);
		}
		TaxiResultVO isCustGetIn = callTaxiApiService.isCustGetIn(userId, accessToken, callTaxiOrder.getJobId(), callTaxiOrder.getCarNo(), order.isNotInCar());
		if (!isCustGetIn.isSuccess()) {
			return Result.createFail(isCustGetIn.getMsg());
		}
		if (!order.isNotInCar()) {
			callTaxiOrder.setTraState(TraState.乘客回報未上車.getTraState());
		}
		callTaxiOrder.setInCar(order.isNotInCar()? 1 : 0);
		callTaxiOrder.setUpdateTime(LocalDateTime.now());
		return Result.status(callTaxiRecordService.updateById(callTaxiOrder));
	}

	@Override
	public boolean updateDispatchQuery(Long userId) {
		String accessToken = getAccessToken(userId);
		if (Func.isBlank(accessToken)) {
			return false;
		}
		TaxiParamResultVO taxiParamResultVO = callTaxiApiService.systemSetting(userId, accessToken);
		if (taxiParamResultVO.isSuccess()) {
			int dispatchQuery = taxiParamResultVO.getParam().getDispatchQuery();
			int dispatchQueryState1 = taxiParamResultVO.getParam().getDispatchQueryState1();
			taxiCacheManager.updateDefaultQueryTaxi(dispatchQuery);
			taxiCacheManager.updateTaxiSearchCar(dispatchQueryState1);
			return true;
		}
		return false;
	}

	@Override
	public Map<String,String> getCityId() {
		Map<String,String> cityType = Maps.newHashMap();
		List<Dict> callTaxiCity = DictCache.getList("call_taxi_city");
		for (Dict dict : callTaxiCity) {
			cityType.put(dict.getDictKey(), dict.getDictValue());
		}
		return cityType;
	}
}
