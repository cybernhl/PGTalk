package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Maps;
import kong.unirest.*;
import kong.unirest.json.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.springblade.common.constant.RedisKeyConstant;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.resource.utils.SmsUtil;
import org.springblade.system.cache.ParamCache;
import org.springblade.third.config.LalaMoveConfig;
import org.springblade.third.model.lalamove.dto.LalaMoveOrderDTO;
import org.springblade.third.model.lalamove.dto.LalaMoveQuotationsDTO;
import org.springblade.third.model.lalamove.enums.LaLaMoveNotifyEventType;
import org.springblade.third.model.lalamove.vo.*;
import org.springblade.third.service.IDeliveryOrderService;
import org.springblade.third.service.LalaMoveApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * lalamove请求接口
 *
 * @author Tyd
 * @date 2021/09/16 15:14
 */
@Slf4j
@Service
public class LalaMoveApiServiceImpl implements LalaMoveApiService {

	@Autowired
	private LalaMoveConfig lalaMoveConfig;

	@Autowired
	private IDeliveryOrderService deliveryOrderService;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Override
	public Result<LalaMoveQuotationVO> quotations(String market, LalaMoveQuotationsDTO dto) {
		String path = "/v2/quotations";
		Result<JSONObject> result = sendRequest(market, HttpMethod.POST.name(), path, JSON.toJSONString(dto));
		if (!result.isSuccess()) {
			return Result.fail(result.getMsg());
		}
		JSONObject data = result.getData();
		return Result.data(JSON.parseObject(data.toString(), LalaMoveQuotationVO.class));
	}

	@Override
	public Result<LalaMoveQuotationVO> orders(String market, LalaMoveOrderDTO dto) {
		String path = "/v2/orders";
		Result<JSONObject> result = sendRequest(market, HttpMethod.POST.name(), path, JSON.toJSONString(dto));
		if (!result.isSuccess()) {
			return Result.fail(result.getMsg());
		}
		JSONObject data = result.getData();
		return Result.data(JSON.parseObject(data.toString(), LalaMoveQuotationVO.class));
	}

	@Override
	public Result tips(String market, String orderId, Integer tips) {
		String action = "/v2/orders/${orderId}/tips";
		String path = PlaceholderUtil.getDefaultResolver().resolveByMap(action, Kv.create().set("orderId", orderId));
		Result<JSONObject> result = sendRequest(market, HttpMethod.PUT.name(), path, Func.toJson(Kv.create().set("tips", tips.toString())));
		if (!result.isSuccess()) {
			return Result.fail(result.getMsg());
		}
		return Result.status(result.isSuccess());
	}

	@Override
	public Result cancel(String market, String orderId) {
		String action = "/v2/orders/${orderId}/cancel";
		String path = PlaceholderUtil.getDefaultResolver().resolveByMap(action, Kv.create().set("orderId", orderId));
		Result<JSONObject> result = sendRequest(market, HttpMethod.PUT.name(), path, "{}");
		if (!result.isSuccess()) {
			return Result.fail(result.getMsg());
		}
		return Result.status(result.isSuccess());
	}

	@Override
	public Result<LalaMoveOrderVO> orderDetail(String market, String orderId) {
		String action = "/v2/orders/${orderId}";
		String path = PlaceholderUtil.getDefaultResolver().resolveByMap(action, Kv.create().set("orderId", orderId));
		Result<JSONObject> result = sendRequest(market, HttpMethod.GET.name(), path, "");
		if (!result.isSuccess()) {
			return Result.fail(result.getMsg());
		}
		JSONObject data = result.getData();
		return Result.data(JSON.parseObject(data.toString(), LalaMoveOrderVO.class));
	}

	@Override
	public Result<LalaMoveDriverVO> driverDetail(String market, String orderId, String driverId) {
		String action = "/v2/orders/${orderId}/drivers/${driverId}";
		String path = PlaceholderUtil.getDefaultResolver().resolveByMap(action, Kv.create().set("orderId", orderId).set("driverId", driverId));
		Result<JSONObject> result = sendRequest(market, HttpMethod.GET.name(), path, "");
		if (!result.isSuccess()) {
			return Result.fail(result.getMsg());
		}
		JSONObject data = result.getData();
		return Result.data(JSON.parseObject(data.toString(), LalaMoveDriverVO.class));
	}

	@Override
	public Result<LalaMoveDriverLocationVO> driverLocation(String market, String orderId, String driverId) {
		String action = "/v2/orders/${orderId}/drivers/${driverId}/location";
		String path = PlaceholderUtil.getDefaultResolver().resolveByMap(action, Kv.create().set("orderId", orderId).set("driverId", driverId));
		Result<JSONObject> result = sendRequest(market, HttpMethod.GET.name(), path, "");
		if (!result.isSuccess()) {
			return Result.fail(result.getMsg());
		}
		JSONObject data = result.getData();
		return Result.data(JSON.parseObject(data.toString(), LalaMoveDriverLocationVO.class));
	}

	/**
	 * 加密
	 * @param method
	 * @param path
	 * @param body
	 * @param timestamp
	 * @return
	 */
	private String encrypt(String method, String path, String body, String timestamp) {
		String rawSignature = timestamp + "\r\n" + method + "\r\n" + path + "\r\n\r\n" + body;
		return DigestUtil.hmacSha256Hex(rawSignature, lalaMoveConfig.getSecret()).toLowerCase();
	}

	/**
	 * 发送请求
	 * @param market
	 * @param method
	 * @param path
	 * @param body
	 * @return
	 */
	private Result<JSONObject> sendRequest(String market, String method, String path, String body) {
		String requestUrl = lalaMoveConfig.getRequestUrl().concat(path);
		String timestamp = Func.toStr(System.currentTimeMillis());
		String signature = encrypt(method, path, body, timestamp);
		String token = lalaMoveConfig.getApiKey() + ':' + timestamp + ':' + signature;
		HttpRequestWithBody request = Unirest.request(method, requestUrl)
			.header("X-LLM-Market", market)
			.header("X-Request-ID", IdWorker.getIdStr())
			.header("Authorization", "hmac " + token);
		HttpResponse<JsonNode> response;
		if (HttpMethod.GET.name().equals(method)) {
			response = request.asJson();
		} else {
			response = request.body(body).contentType(MimeTypes.JSON).asJson();
		}
		if (response.isSuccess()) {
			return Result.data(response.getBody().getObject());
		}
		return Result.fail(response.getBody().getObject().getString("message"));
	}

	@Override
	public Result notify(Map<String, Object> params) {
		if (Func.isEmpty(params)) {
			return Result.success(TipConstant.SUCCESS);
		}
		String json = JSON.toJSONString(params, SerializerFeature.SortField);
		LaLaMoveNotifyVO laLaMoveNotifyVO = JSON.parseObject(json, LaLaMoveNotifyVO.class, Feature.OrderedField);
		if (!laLaMoveNotifyVO.getApiKey().equals(lalaMoveConfig.getApiKey())) {
			log.error("LaLaMove回调通知,ApiKey驗簽失敗====={}", json);
			return Result.createFail("驗簽失敗");
		}
		if (!checkNotifySignature(laLaMoveNotifyVO.getSignature(), laLaMoveNotifyVO.getData(), laLaMoveNotifyVO.getTimestamp())) {
			log.error("LaLaMove回调通知,Signature驗簽失敗====={}", json);
			return Result.fail("驗簽失敗");
		}
		LaLaMoveNotifyEventType laLaMoveNotifyEventType = LaLaMoveNotifyEventType.valueOf(laLaMoveNotifyVO.getEventType());
		log.info("LaLaMove{}回调通知====={}", laLaMoveNotifyEventType.getEventType(), json);
		com.alibaba.fastjson.JSONObject data = JSON.parseObject(StringEscapeUtils.unescapeHtml(laLaMoveNotifyVO.getData()));
		switch (laLaMoveNotifyEventType) {
			case ORDER_REPLACED:
				com.alibaba.fastjson.JSONObject order = data.getJSONObject("order");
				String currentOrderId = order.getString("orderId");
				String prevOrderId = data.getString("prevOrderId");
				return deliveryOrderService.orderReplace(currentOrderId, prevOrderId);
			case ORDER_STATUS_CHANGED:
				LaLaMoveOrderStatusNotifyVO laLaMoveOrderStatusNotifyVO = JSON.parseObject(data.getString("order"), LaLaMoveOrderStatusNotifyVO.class);
				return deliveryOrderService.updateOrderStatus(laLaMoveOrderStatusNotifyVO);
			case WALLET_BALANCE_CHANGED:
				LaLaMoveWalletBalanceNotifyVO laLaMoveWalletBalanceNotifyVO = JSON.parseObject(data.getString("balance"), LaLaMoveWalletBalanceNotifyVO.class);
				return walletBalanceChange(laLaMoveWalletBalanceNotifyVO);
		}
		return Result.success(laLaMoveNotifyEventType.getEventType());
	}

	/**
	 * 验签
	 * @param signature
	 * @param data
	 * @param timestamp
	 * @return
	 */
	private boolean checkNotifySignature(String signature, String data, String timestamp) {
		String body = StringEscapeUtils.unescapeHtml(data);
		String encrypt = encrypt(HttpMethod.POST.name(), "/pgTalk-third/lalamove/notify", body, timestamp);
		return signature.equals(encrypt);
	}

	/**
	 * 保证金变更
	 * @param laLaMoveWalletBalanceNotifyVO
	 * @return
	 */
	private Result walletBalanceChange(LaLaMoveWalletBalanceNotifyVO laLaMoveWalletBalanceNotifyVO) {
		String amount = laLaMoveWalletBalanceNotifyVO.getAmount();
		log.info("當前外送服務保證金餘額：{}", amount);
		if (Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否启用LaLaMove保證金通知.getCode()), false)) {
			bladeStringRedis.set(RedisKeyConstant.DELIVERY_BAIL_BALANCE, amount);
			return Result.success("未開啟保證金通知");
		}
		int threshold = Func.toInt(ParamCache.getValue(SysConfigEnum.LaLaMove保證金阈值.getCode()), 5000);
		if (threshold >= Func.toInt(amount)) {
			String phone = ParamCache.getValue(SysConfigEnum.LaLaMove保證金通知.getCode());
			if (Func.isNotBlank(phone)) {
				Map<String, String> params = Maps.newHashMap();
				params.put("amount", amount);
				SmsUtil.sendMessage("delivery_bail_balance", params, phone);
			}
		}
		bladeStringRedis.set(RedisKeyConstant.DELIVERY_BAIL_BALANCE, amount);
		return Result.success("保证金变更成功");
	}
}
