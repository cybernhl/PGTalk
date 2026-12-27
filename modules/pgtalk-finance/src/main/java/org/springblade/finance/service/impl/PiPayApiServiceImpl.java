package org.springblade.finance.service.impl;

import com.google.common.collect.Lists;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.config.PiPayConfig;
import org.springblade.finance.model.dto.PiPayRequestDTO;
import org.springblade.finance.model.vo.PiPayOrderInfoVO;
import org.springblade.finance.service.PiPayApiService;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PiPay
 *
 * @author Tyd
 * @date 2021/02/20 16:18
 */
@Slf4j
@Service
public class PiPayApiServiceImpl implements PiPayApiService {

    @Autowired
    private PiPayConfig piPayConfig;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String PI_PAY_AUTH_TOKEN = "PiPayAuthToken";

	public static final String PI_PAY_TOKEN_KEY = "pcpay-token";

	public PiPayApiServiceImpl() {
		Unirest.config().verifySsl(false);
	}

	private String generateToken() {
		String token = bladeStringRedis.get(PI_PAY_AUTH_TOKEN);
		if (Func.isNotBlank(token)) {
			return token;
		}
		String action = piPayConfig.getRequestUrl() + "/v1/token";
		HttpResponse<JsonNode> response = Unirest.post(action)
			.basicAuth(piPayConfig.getAppId(), piPayConfig.getSecretCode())
			.asJson();
		if (response.isSuccess()) {
			JSONObject jsonObject = response.getBody().getObject();
			token = jsonObject.getString("token");
			Long expiredTime = jsonObject.getLong("expired_in");
			bladeStringRedis.setEx(PI_PAY_AUTH_TOKEN, token, expiredTime - 600);
			return token;
		}
		return "";
	}


	@Override
	public Result generateOrders(String transactionId, String transactionDesc, Integer amount) {
		String action = piPayConfig.getRequestUrl() + "/v1/payment";
		List<String> payTypes = Lists.newArrayList();
		payTypes.add("CARD");
		List<PiPayRequestDTO.Items> items = Lists.newArrayList();
		String avatar = ParamCache.getValue(ParamConstant.DEFAULT_AVATAR);
		items.add(new PiPayRequestDTO.Items().setName(transactionDesc).setUrl(avatar));
		PiPayRequestDTO piPayRequestDTO = new PiPayRequestDTO();
		piPayRequestDTO.setOrder_id(transactionId);
		piPayRequestDTO.setAmount(amount);
		piPayRequestDTO.setPay_type(payTypes);
		piPayRequestDTO.setItems(items);
		piPayRequestDTO.setNotify_url(piPayConfig.getCallbackUrl());
		piPayRequestDTO.setReturn_url(piPayConfig.getSuccessReturnUrl() + "?orderId=" + transactionId);
		piPayRequestDTO.setFail_return_url(piPayConfig.getFailReturnUrl()+ "?orderId=" + transactionId);
		HttpResponse<JsonNode> response = Unirest.post(action)
			.basicAuth(piPayConfig.getAppId(), piPayConfig.getSecretCode())
			.header(PI_PAY_TOKEN_KEY, generateToken())
			.body(piPayRequestDTO)
			.asJson();
		JSONObject jsonObject = response.getBody().getObject();
		if (response.isSuccess()) {
			return Result.data(jsonObject.getString("payment_url"));
		}
		return Result.fail(jsonObject.getString("message"));
	}

	@Override
	public Result<PiPayOrderInfoVO> queryOrder(String orderNo) {
		String action = piPayConfig.getRequestUrl() + "/v1/payment/{orderNo}";
		HttpResponse<PiPayOrderInfoVO> response = Unirest.get(action)
			.basicAuth(piPayConfig.getAppId(), piPayConfig.getSecretCode())
			.header(PI_PAY_TOKEN_KEY, generateToken())
			.routeParam("orderNo", orderNo)
			.asObject(PiPayOrderInfoVO.class);
		if (response.isSuccess()) {
			return Result.data(response.getBody());
		}
		return Result.fail("查询交易失败");
	}
}
