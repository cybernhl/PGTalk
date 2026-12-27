package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.HmacUtils;
import org.springblade.common.utils.Result;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.config.LinePayConfig;
import org.springblade.finance.model.dto.LinePaymentRequestDTO;
import org.springblade.finance.model.vo.LinePayResponseVO;
import org.springblade.finance.service.LinePayApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * LinePay支付
 *
 * @author Tyd
 * @date 2021/07/14 14:13
 */
@Slf4j
@Service
public class LinePayApiServiceImpl implements LinePayApiService {

	@Autowired
	private LinePayConfig linePayConfig;

	@Override
	public String checkPaymentStatus(String transactionId) {
		String requestUri = String.format("/v3/payments/requests/%s/check", transactionId);
		String requestUrl = linePayConfig.getRequestUrl() + requestUri;
		Map<String, String> headers = buildHeaders(requestUri, "");
//		final InetSocketAddress address = new InetSocketAddress("192.168.2.55", 10809);
		JsonNode result = HttpRequest.get(requestUrl)
			.addHeader(headers)
//			.proxy(address)
			.execute()
			.asJsonNode();
		return result.get("returnCode").asText();
	}

	@Override
	public Result<LinePayResponseVO.Info> generateOrders(LinePaymentRequestDTO dto) {
		String requestUri = "/v3/payments/request";
		String requestBody = Func.toJson(dto);
		return sendRequest(requestUri, requestBody);
	}

	@Override
	public Result<LinePayResponseVO.Info> confirmOrders(String transactionId, String currency, BigDecimal amount) {
		String requestUri = String.format("/v3/payments/%s/confirm", transactionId);
		Map<String, Object> params = Maps.newHashMap();
		params.put("currency", currency);
		params.put("amount", amount);
		String requestBody = Func.toJson(params);
		return sendRequest(requestUri, requestBody);
	}

	/**
	 * 加密
	 * @param keys
	 * @param data
	 * @return
	 */
	public static String encrypt(final String keys, final String data) {
		return toBase64String(HmacUtils.getHmacSha256(keys.getBytes()).doFinal(data.getBytes()));
	}

	public static String toBase64String(byte[] bytes) {
		byte[] byteArray = Base64.encodeBase64(bytes);
		return new String(byteArray);
	}

	/**
	 * 发送请求
	 * @param requestUri
	 * @param requestBody
	 * @return
	 */
	private Result<LinePayResponseVO.Info> sendRequest(String requestUri, String requestBody) {
		String requestUrl = linePayConfig.getRequestUrl() + requestUri;
		Map<String, String> headers = buildHeaders(requestUri, requestBody);
//		final InetSocketAddress address = new InetSocketAddress("192.168.2.55", 10809);
		String result = HttpRequest.post(requestUrl)
			.addHeader(headers)
//			.proxy(address)
			.bodyString(requestBody)
			.execute()
			.asString();
		log.info("LinePay请求地址:{}, 请求参数:{}, 请求结果: \n {}", requestUri, requestBody, result);
		LinePayResponseVO linePayResponseVO = JsonUtil.readValue(result, LinePayResponseVO.class);
		if (linePayResponseVO.isNotSuccess()) {
			return Result.fail(linePayResponseVO.getReturnMessage());
		}
		return Result.data(linePayResponseVO.getInfo());
	}

	private Map<String, String> buildHeaders(String requestUri, String requestBody) {
		String nonce = IdWorker.get32UUID();
		String channelSecret = linePayConfig.getChannelSecret();
		String signatureData = channelSecret + requestUri + requestBody + nonce;
		String signature = encrypt(channelSecret, signatureData);
		Map<String, String> headers = Maps.newHashMap();
		headers.put("X-LINE-ChannelId", linePayConfig.getChannelId());
		headers.put("X-LINE-Authorization-Nonce", nonce);
		headers.put("X-LINE-Authorization", signature);
		return headers;
	}
}
