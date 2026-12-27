package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import kong.unirest.HttpResponse;
import kong.unirest.Unirest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.utils.ApiResult;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.third.config.cqhaircut.CqHaircutConfig;
import org.springblade.third.service.CqHaircutApiService;
import org.springblade.third.utils.AESUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @author Tyd
 * @date 2021/04/12 14:26
 */
@Slf4j
@Service
public class CqHaircutApiServiceImpl implements CqHaircutApiService {

    @Autowired
    private CqHaircutConfig cqHaircutConfig;

    @Override
    public ApiResult isExistUser(String phone) {
        Map<String, String> params = Maps.newHashMap();
        params.put("phone_number", phone);
        ApiResult sendRequest = sendRequest(cqHaircutConfig.getUserInfoUrl(), JSON.toJSONString(params));
        if (!sendRequest.isSuccess()) {
        	return ApiResult.fail(TipConstant.ACCOUNT_NOT_FOUND);
        }
        String result = sendRequest.getData().toString();
        JSONArray jsonArray = JSONArray.parseArray(result);
        JSONObject jsonObject = jsonArray.getJSONObject(0);
        Integer status = jsonObject.getInteger("status");
        if (status == 1) {
            return ApiResult.status(true);
        }
		return ApiResult.fail(TipConstant.ACCOUNT_NOT_FOUND);
    }

    @Override
    public ApiResult getBalance(String phone) {
        Map<String, String> params = Maps.newHashMap();
        params.put("phone_number", phone);
        ApiResult sendRequest = sendRequest(cqHaircutConfig.getUserInfoUrl(), JSON.toJSONString(params));
        if (!sendRequest.isSuccess()) {
            return ApiResult.fail("用戶不存在");
        }
		String result = sendRequest.getData().toString();
        JSONArray jsonArray = JSONArray.parseArray(result);
        JSONObject jsonObject = jsonArray.getJSONObject(0);
        Integer status = jsonObject.getInteger("status");
        if (status == 1) {
            return ApiResult.data(jsonObject.getBigDecimal("amt"));
        }
        return ApiResult.fail("用戶不存在");
    }

    @Override
    public ApiResult recharge(String phone, String orderNo, BigDecimal amount) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("phone_number", phone);
        params.put("order_number", orderNo);
        params.put("points", amount);
        ApiResult sendRequest = sendRequest(cqHaircutConfig.getRechargeUrl(), JSON.toJSONString(params));
        if (!sendRequest.isSuccess()) {
            return ApiResult.fail("儲值失敗");
        }
		String result = sendRequest.getData().toString();
        JSONArray jsonArray = JSONArray.parseArray(result);
        JSONObject jsonObject = jsonArray.getJSONObject(0);
        String tradeNo = jsonObject.getString("trade_no");
        if (StringUtils.isNotBlank(tradeNo)) {
            return ApiResult.data(tradeNo);
        }
        return ApiResult.fail("儲值失敗");
    }

    /**
     * 发送请求
     * @param requestUrl
     * @param body
     * @return
     */
    private ApiResult sendRequest(String requestUrl, String body) {
        try {
            String encrypt = AESUtil.encryptHex(body, cqHaircutConfig.getSecretKey(), cqHaircutConfig.getSecretIv());
            Map<String, Object> params = Maps.newHashMap();
            params.put("TradeInfo", encrypt);
            params.put("Version", "1001");
            log.info("CQ理发调用:{},请求数据=={}", requestUrl,  body);
            HttpResponse<String> response = Unirest.post(requestUrl)
                    .fields(params)
                    .asString();
            if (response.isSuccess()) {
                String responseBody = response.getBody();
                log.info("CQ理发调用:{},响应数据:{}", requestUrl, responseBody);
                return ApiResult.data(responseBody);
            }
        } catch (Exception e) {
            log.error("CQ理髮请求失败：" + e.getMessage(), e);
        }
        return ApiResult.fail(TipConstant.NETWORK_BUSY);
    }
}
