package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.http.ResponseSpec;
import org.springblade.core.tool.utils.Base64Util;
import org.springblade.core.tool.utils.Func;
import org.springblade.third.config.CallTaxiConfig;
import org.springblade.third.model.taxi.TaxiAddress;
import org.springblade.third.model.taxi.TaxiSpecOrder;
import org.springblade.third.model.taxi.dto.*;
import org.springblade.third.model.taxi.vo.*;
import org.springblade.third.service.CallTaxiApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 大車隊叫車服務
 *
 * @author Tyd
 * @date 2021/12/07 16:57
 */
@Slf4j
@Service
public class CallTaxiApiServiceImpl implements CallTaxiApiService {

	@Autowired
	private CallTaxiConfig callTaxiConfig;

	@Override
	public TaxiAuthResultVO dispatchAuth(Long userId) {
		String url = callTaxiConfig.getRequestUrl().concat("/DispatchAuth");
		String encrypt = callTaxiConfig.getCompanySecret() + callTaxiConfig.getServiceToken() + userId;
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("CompanyId", callTaxiConfig.getCompanyId());
		params.put("ServiceToken", callTaxiConfig.getServiceToken());
		params.put("Signature", Signature);
		params.put("UserId", userId.toString());
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().onFailed(((request, e) -> {
				log.error("大車隊叫車服務獲取授權異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
		return JSON.parseObject(result, TaxiAuthResultVO.class);
	}

	@Override
	public TaxiParamResultVO systemSetting(Long userId, String accessToken) {
		String url = callTaxiConfig.getRequestUrl().concat("/Settings/Common");
		String encrypt = callTaxiConfig.getCompanySecret() + callTaxiConfig.getServiceToken() + accessToken + "Settings";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("SrvType", 2);
		params.put("AccessToken", accessToken);
		params.put("Signature", Signature);
		params.put("UserId", userId);
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().onFailed(((request, e) -> {
				log.error("大車隊叫車服務獲取系統設置異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
		return JSON.parseObject(result, TaxiParamResultVO.class);
	}

	@Override
	public TaxiOrderSrvListResultVO getOrderSrvList(Long userId, Integer srvType, String accessToken) {
		String url = callTaxiConfig.getRequestUrl().concat("/Settings/OrderSrvList");
		String encrypt = callTaxiConfig.getCompanySecret() + callTaxiConfig.getServiceToken() + accessToken + "Settings";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("SrvType", srvType);
		params.put("AccessToken", accessToken);
		params.put("Signature", Signature);
		params.put("UserId", userId);
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().onFailed(((request, e) -> {
				log.error("大車隊叫車服務獲取服務地區異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
		return JSON.parseObject(result, TaxiOrderSrvListResultVO.class);
	}

	@Override
	public TaxiYellowEstimatedResultVO getYellowTaxiEstimatedFare(Long userId, String accessToken, TaxiYellowEstimatedFareDTO taxiEstimatedFareDTO) {
		String url = callTaxiConfig.getRequestUrl().concat("/EstimatedFare/Taxi");
		String encrypt = callTaxiConfig.getCompanySecret() + callTaxiConfig.getServiceToken() + accessToken + "EstimatedFare";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", userId);
		params.put("Time", taxiEstimatedFareDTO.getTime());
		params.put("GoogleResult", false);
		params.put("Mode", taxiEstimatedFareDTO.getMode());
		params.put("CityID", taxiEstimatedFareDTO.getCityID());
		params.put("OnAddr", taxiEstimatedFareDTO.getOnAddress());
		params.put("OffAddr", taxiEstimatedFareDTO.getOffAddress());
		params.put("AccessToken", accessToken);
		params.put("Signature", Signature);
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().onFailed(((request, e) -> {
				log.error("大車隊叫車服務獲取小黃車估價異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
		return JSON.parseObject(result, TaxiYellowEstimatedResultVO.class);
	}

	@Override
	public TaxiExEstimatedResultVO getExTaxiEstimatedFare(Long userId, String accessToken, TaxiExEstimatedFareDTO taxiEstimatedFareDTO) {
		String url = callTaxiConfig.getRequestUrl().concat("/EstimatedFare/Ex");
		String encrypt = callTaxiConfig.getCompanySecret() + callTaxiConfig.getServiceToken() + accessToken + "EstimatedFare";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", userId);
		params.put("Time", taxiEstimatedFareDTO.getTime());
		params.put("CarType", taxiEstimatedFareDTO.getCarType());
		params.put("SpecOrder", taxiEstimatedFareDTO.getSpecOrder());
		params.put("GoogleResult", false);
		params.put("IsQuotation", false);
		params.put("Fee", 0);
		params.put("CityID", taxiEstimatedFareDTO.getCityID());
		params.put("OnAddr", taxiEstimatedFareDTO.getOnAddress());
		params.put("OffAddr",taxiEstimatedFareDTO.getOffAddress());
		params.put("AccessToken", accessToken);
		params.put("Signature", Signature);
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().onFailed(((request, e) -> {
				log.error("大車隊叫車服務獲取多元估價異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
		return JSON.parseObject(result, TaxiExEstimatedResultVO.class);
	}

	@Override
	public TaxiVehiclesResultVO dispatchQuery(Long userId, String accessToken) {
		String url = callTaxiConfig.getRequestUrl().concat("/DispatchQuery");
		String encrypt = callTaxiConfig.getCompanySecret() + callTaxiConfig.getServiceToken() + accessToken + "Query";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", userId);
		params.put("AccessToken", accessToken);
		params.put("Signature", Signature);
		params.put("NotConvTraState9", false);
		String body = JSON.toJSONString(params);
		log.debug("訂單查詢請求參數===={}", body);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().onFailed(((request, e) -> {
				log.error("大車隊叫車服務查詢訂單異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
		log.debug("訂單查詢響應參數===={}", result);
		return JSON.parseObject(result, TaxiVehiclesResultVO.class);
	}

	@Override
	public TaxiOrderResultVO dispatchOrder(Long userId, String accessToken, CallOrderDTO order) {
		TaxiCallOrder taxiCallOrder = new TaxiCallOrder()
			.setCustPhone(order.getCustPhone())
			.setCustName(order.getCustName())
			.setCustTitle(order.getCustTitle())
			.setBookTime(order.getBookTime())
			.setAmount(order.getAmount())
			.setAddress(new TaxiAddress()
				.setFuzzyAddr(order.getAddress().getAddress()).setLat(order.getAddress().getLatitude()).setLng(order.getAddress().getLongitude()))
			.setMemo(order.getMemo())
			.setPaidType(0)
			.setSpecOrder(new TaxiSpecOrder())
			.setSvcType(order.getSvcType());
		if (Func.isNotEmpty(order.getTargetAddress())) {
			taxiCallOrder.setTargetAddr(new TaxiAddress()
				.setFuzzyAddr(order.getTargetAddress().getAddress()).setLat(order.getTargetAddress().getLatitude()).setLng(order.getTargetAddress().getLongitude()));
		}
		String url = callTaxiConfig.getRequestUrl().concat("/DispatchOrder");
		String encrypt = callTaxiConfig.getCompanySecret() + callTaxiConfig.getServiceToken() + accessToken + "Order";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", userId);
		params.put("ExtInfo", false);
		params.put("AutoDispatch", false);
		params.put("AccessToken", accessToken);
		params.put("Signature", Signature);
		params.put("Order", taxiCallOrder);
		String body = JSON.toJSONString(params);
		log.debug("小黃叫車請求參數===={}", body);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().onFailed(((request, e) -> {
				log.error("大車隊叫車服務小黃車下單異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
		log.debug("小黃叫車響應參數===={}", result);
		return JSON.parseObject(result, TaxiOrderResultVO.class);
	}

	@Override
	public TaxiOrderResultVO dispatchOrderEx(Long userId, String accessToken, ExTaxiCallOrder order) {
		String url = callTaxiConfig.getRequestUrl().concat("/DispatchOrder/Ex");
		String encrypt = callTaxiConfig.getCompanySecret() + callTaxiConfig.getServiceToken() + accessToken + "Order";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", userId);
		params.put("ExtInfo", false);
		params.put("AutoDispatch", false);
		params.put("AccessToken", accessToken);
		params.put("Signature", Signature);
		params.put("Order", order);
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().onFailed(((request, e) -> {
				log.error("大車隊叫車服務多元下單異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
		return JSON.parseObject(result, TaxiOrderResultVO.class);
	}

	@Override
	public TaxiCancelOrderResultVO dispatchCancel(Long userId, String accessToken, String jobId, String cause) {
		String url = callTaxiConfig.getRequestUrl().concat("/DispatchCancel");
		String encrypt = callTaxiConfig.getCompanySecret() + callTaxiConfig.getServiceToken() + accessToken + "Cancel";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", userId);
		params.put("JobId", jobId);
		params.put("Cause", cause);
		params.put("AccessToken", accessToken);
		params.put("Signature", Signature);
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().onFailed(((request, e) -> {
				log.error("大車隊叫車服務取消下單異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
		return JSON.parseObject(result, TaxiCancelOrderResultVO.class);
	}

	@Override
	public TaxiResultVO isCustGetIn(Long userId, String accessToken, String jobId, String carNo, boolean getIn) {
		String url = callTaxiConfig.getRequestUrl().concat("/IsCustGetIn");
		String encrypt = callTaxiConfig.getCompanySecret() + callTaxiConfig.getServiceToken() + accessToken + "GetIn";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", userId);
		params.put("JobId", jobId);
		params.put("CarNo", carNo);
		params.put("GetIn", getIn);
		params.put("AccessToken", accessToken);
		params.put("Signature", Signature);
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().onFailed(((request, e) -> {
				log.error("大車隊叫車服務取消下單異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
		return JSON.parseObject(result, TaxiResultVO.class);
	}
}
