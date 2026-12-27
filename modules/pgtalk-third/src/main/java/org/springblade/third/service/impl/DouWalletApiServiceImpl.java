package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import kong.unirest.HttpResponse;
import kong.unirest.Unirest;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.third.config.duowallet.DouWalletConfig;
import org.springblade.third.model.dto.DouWalletRequestDTO;
import org.springblade.third.model.vo.DouWalletCurrencyVO;
import org.springblade.third.model.vo.DouWalletUserVO;
import org.springblade.third.service.DouWalletApiService;
import org.springblade.third.utils.AESUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 多多钱包
 *
 * @author Tyd
 * @date 2021/03/03 16:46
 */
@Log4j2
@Service
public class DouWalletApiServiceImpl implements DouWalletApiService {

    @Autowired
    private DouWalletConfig douWalletConfig;

    public static final String SUCCESS = "DW00000";

    @Override
    public Result bind(Long userId, String platformAccount, String thirdAccount, String authCode) {
        DouWalletRequestDTO requestDTO = new DouWalletRequestDTO();
        requestDTO.setPlatform(douWalletConfig.getPlatform());
        requestDTO.setUn(thirdAccount);
        requestDTO.setCode(authCode);
        requestDTO.setSrcUserId(userId.toString());
        requestDTO.setSrcUserAccount(platformAccount);
        requestDTO.setSrcRefCode("");
        Result bind = sendRequest("bind", JSON.toJSONString(requestDTO));
        if (!bind.isSuccess()) {
            return bind;
        }
        String result = bind.getData().toString();
        if (StringUtils.isBlank(result)) {
            return Result.fail(TipConstant.NETWORK_BUSY);
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        String code = jsonObject.getString("code");
        if (!StringUtils.equals(SUCCESS, code)) {
            return Result.fail(TipConstant.BIND_FAILED);
        }
        return Result.data(jsonObject.getString("token"));
    }

    @Override
    public Result unBind(String token) {
        DouWalletRequestDTO requestDTO = new DouWalletRequestDTO();
        requestDTO.setPlatform(douWalletConfig.getPlatform());
        requestDTO.setToken(token);
        Result unbind = sendRequest("unbind", JSON.toJSONString(requestDTO));
        if (!unbind.isSuccess()) {
            return unbind;
        }
        String result = unbind.getData().toString();
        if (StringUtils.isBlank(result)) {
            return Result.fail(TipConstant.NETWORK_BUSY);
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        String code = jsonObject.getString("code");
        if (!StringUtils.equals(SUCCESS, code)) {
            return Result.fail(TipConstant.UNBIND_ERROR);
        }
        return Result.status(true);
    }

    @Override
    public Result getUser(String token) {
        DouWalletRequestDTO requestDTO = new DouWalletRequestDTO();
        requestDTO.setPlatform(douWalletConfig.getPlatform());
        requestDTO.setToken(token);
        Result getUser = sendRequest("getUser", JSON.toJSONString(requestDTO));
        if (!getUser.isSuccess()) {
            return getUser;
        }
        String result = getUser.getData().toString();
        if (StringUtils.isBlank(result)) {
            return Result.fail(TipConstant.NETWORK_BUSY);
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        String code = jsonObject.getString("code");
        if (!StringUtils.equals(SUCCESS, code)) {
            return Result.fail(TipConstant.ERROR);
        }
        JSONArray user = jsonObject.getJSONArray("user");
        DouWalletUserVO userVO = user.getObject(0, DouWalletUserVO.class);
        return Result.data(userVO);
    }

    @Override
    public Result getCurrency() {
        Result getCurrency = sendRequest("getCurrency", "");
        if (!getCurrency.isSuccess()) {
            return getCurrency;
        }
        String result = getCurrency.getData().toString();
        if (StringUtils.isBlank(result)) {
            return Result.fail(TipConstant.NETWORK_BUSY);
        }
        List<DouWalletCurrencyVO> currencyVOS = JSONArray.parseArray(result, DouWalletCurrencyVO.class);
        return Result.data(currencyVOS);
    }

    @Override
    public Result getBalance(String token) {
        DouWalletRequestDTO requestDTO = new DouWalletRequestDTO();
        requestDTO.setPlatform(douWalletConfig.getPlatform());
        requestDTO.setToken(token);
        requestDTO.setCurrencyId(douWalletConfig.getCurrencyId());
        Result getBalance = sendRequest("getBalance", JSON.toJSONString(requestDTO));
        if (!getBalance.isSuccess()) {
            return getBalance;
        }
        String result = getBalance.getData().toString();
        if (StringUtils.isBlank(result)) {
            return Result.fail(TipConstant.NETWORK_BUSY);
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        String code = jsonObject.getString("code");
        if (!StringUtils.equals(SUCCESS, code)) {
            return Result.fail(TipConstant.ERROR);
        }
        return Result.data(jsonObject.getBigDecimal("balance"));
    }

    @Override
    public Result withdraw(String token, String title, String srcPoId, String pwTrade, BigDecimal amount) {
        DouWalletRequestDTO requestDTO = new DouWalletRequestDTO();
        requestDTO.setPlatform(douWalletConfig.getPlatform());
        requestDTO.setToken(token);
        requestDTO.setCurrencyId(douWalletConfig.getCurrencyId());
        requestDTO.setTitle(title);
        requestDTO.setSrcPoId(srcPoId);
        requestDTO.setPwTrade(pwTrade);
        requestDTO.setAmount(amount);
        Result withdraw = sendRequest("withdraw", JSON.toJSONString(requestDTO));
        if (!withdraw.isSuccess()) {
            return withdraw;
        }
        String result = withdraw.getData().toString();
        if (StringUtils.isBlank(result)) {
            return Result.fail(TipConstant.NETWORK_BUSY);
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        String code = jsonObject.getString("code");
        if (!StringUtils.equals(SUCCESS, code)) {
            return Result.fail(TipConstant.WITHDRAW_ERROR);
        }
        return Result.data(jsonObject.getBigDecimal("balance"));
    }

    private String encryptTest(String body) {
        if (StringUtils.isBlank(body)) {
            return body;
        }
        HttpResponse<String> response = Unirest.post(douWalletConfig.getRequestUrl())
                .body(body)
                .routeParam("action", "encryptTest")
                .routeParam("platform", douWalletConfig.getPlatform())
                .asString();
        return response.getBody();
    }

    private String decryptTest(String body) {
        HttpResponse<String> response = Unirest.post(douWalletConfig.getRequestUrl())
                .body(body)
                .routeParam("action", "decryptTest")
                .routeParam("platform", douWalletConfig.getPlatform())
                .asString();
        return response.getBody();
    }

    /**
     * 发送请求
     * @param action
     * @param body
     * @return
     */
    private Result sendRequest(String action, String body) {
        try {
            log.info("多多钱包调用:{},请求数据=={}", action,  body);
            String encrypt = Base64.encodeBase64String(AESUtil.encrypt(body, douWalletConfig.getSecretKey(), douWalletConfig.getSecretIv()).getBytes("UTF-8"));
            HttpResponse<String> response = Unirest.post(douWalletConfig.getRequestUrl())
                    .body(encrypt)
                    .routeParam("action", action)
                    .routeParam("platform", douWalletConfig.getPlatform())
                    .asString();
            if (response.isSuccess()) {
                String responseBody = response.getBody();
                log.info("多多钱包调用:{},响应数据:{}", action, responseBody);
                String decrypt = AESUtil.decrypt(new String(Base64.decodeBase64(responseBody), "UTF-8"), douWalletConfig.getSecretKey(), douWalletConfig.getSecretIv());
                log.info("多多钱包调用:{},解密数据=={}", action, decrypt);
                return Result.data(decrypt);
            }
        } catch (Exception e) {
            log.error("多多钱包请求失败：" + e.getMessage(), e);
        }
        return Result.fail(TipConstant.NETWORK_BUSY);
    }
}
