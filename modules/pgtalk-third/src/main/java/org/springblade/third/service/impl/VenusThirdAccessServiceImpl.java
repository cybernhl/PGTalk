package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.utils.Result;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.tool.api.R;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.enums.ThirdType;
import org.springblade.im.user.entity.UserAuths;
import org.springblade.im.user.feign.IUserThirdAuthClient;
import org.springblade.third.config.third.ThirdAuthConfig;
import org.springblade.third.utils.ApiUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * 金砖接入实现类
 *
 * @author Tyd
 * @date 2020/3/12 11:09
 */
@Service(value = "jz")
public class VenusThirdAccessServiceImpl extends AbstractThirdAccessService {

    @Autowired
    private ThirdAuthConfig thirdAuthConfig;

    @Autowired
    private IUserThirdAuthClient userThirdAuthClient;

    @Override
    public ThirdType getType() {
        return ThirdType.JZ;
    }

    @Override
    public Result authorization() {

        String url = thirdAuthConfig.getJz_url().concat("/imAuthorization/sendReq");

        HashMap<String, String> map = Maps.newHashMap();
        map.put("appId", thirdAuthConfig.getJz_appId());

        Result responseData = sendRequest(url, map);

        return responseData;
    }

    @Override
    public Result getUserInfo(String data) {

        String dataKey = thirdAuthConfig.getJz_dataKey();

        String decodeData = ApiUtils.decodeData(dataKey, data);

        if (StringUtils.isBlank(decodeData)) {
            return Result.createFail(TipConstant.ERROR);
        }

        Map<String, String> resultMap = ApiUtils.toMap(decodeData);

        String url = thirdAuthConfig.getJz_url().concat("/imAuthorization/getUserInfo");

        Map<String, String> map = Maps.newHashMap();
        map.put("uid", resultMap.get("uid").toString());
        map.put("access_token", resultMap.get("access_token").toString());

        Result responseData = sendRequest(url, map);

        return responseData;
    }

    @Override
    public Result addMoney(Long userId, String currency, BigDecimal amount) {

		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId, "jz");
		if (!userThirdAuth.isSuccess()) {
			return Result.createFail(TipConstant.BIND_FAILED);
		}
		UserAuths auths = userThirdAuth.getData();

        String url = thirdAuthConfig.getJz_url().concat("/thirdcapital/addPoint");

        Map<String, String> map = Maps.newHashMap();
        map.put("uid", auths.getIdentifier());
        map.put("currency_type", currency);
        map.put("coin_type", "DB");
        map.put("point", amount.toPlainString());
        map.put("transfer_desc", "第三方提现增加：" + amount);

        Result responseData = sendRequest(url, map);

        return responseData;
    }

    @Override
    public Result subMoney(Long userId, String currency, BigDecimal amount) {

		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId, "jz");
		if (!userThirdAuth.isSuccess()) {
			return Result.createFail(TipConstant.BIND_FAILED);
		}
		UserAuths auths = userThirdAuth.getData();

        String url = thirdAuthConfig.getJz_url().concat("/thirdcapital/removePoint");

        Map<String, String> map = Maps.newHashMap();
        map.put("uid", auths.getIdentifier());
        map.put("currency_type", currency);
        map.put("coin_type", "DB");
        map.put("point", amount.toPlainString());
        map.put("transfer_desc", "PGTalk充值扣除：" + amount + currency);

        Result responseData = sendRequest(url, map);

        return responseData;
    }

    @Override
    public Result getBalance(long userId, List<String> currencyList) {

		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId, "jz");
		if (!userThirdAuth.isSuccess()) {
			return Result.createFail(TipConstant.BIND_FAILED);
		}
		UserAuths auths = userThirdAuth.getData();

        if (Objects.isNull(auths)) {
            return Result.createFail(TipConstant.UN_AUTHORIZED);
        }

        String url = thirdAuthConfig.getJz_url().concat("/imAuthorization/getBalance");

        Map<String, String> map = Maps.newHashMap();
        map.put("uid", auths.getIdentifier());
        map.put("currency_type", StringUtils.join(currencyList, ","));

        Result responseData = sendRequest(url, map, false);

        return responseData;
    }

    private Result sendRequest(String url, Map<String, String> map) {
        return sendRequest(url, map, true);
    }

    /**
     * 发送请求
     *
     * @author Tyd
     * @date 2020/2/22 16:48
     */
    private Result sendRequest(String url, Map<String, String> map, boolean flag) {

        String appId = thirdAuthConfig.getJz_appId();

        String appSecretKey = thirdAuthConfig.getJz_secretKey();

        String appDataKey = thirdAuthConfig.getJz_dataKey();

        String inputData = ApiUtils.encodeData(appDataKey, ApiUtils.toJson(map));

        Map<String, String> params = new TreeMap<>();
        params.put("Input_Data", inputData);

        Map<String, String> generateData = ApiUtils.generateData(appId, appSecretKey, params);

        String postJson = HttpRequest.post(url).disableSslValidation().bodyJson(generateData).execute().asString();
        if (StringUtils.isBlank(postJson)) {
            return Result.createFail(TipConstant.ERROR);
        }
        Result result = JSONObject.parseObject(postJson, Result.class);

        if (!result.isSuccess()) {
            return Result.createFail(result.getMsg());
        }

        String dataString = result.getData().toString();

        String decodeData = ApiUtils.decodeData(appDataKey, dataString);

        return Result.createSuccessData(flag?ApiUtils.toMap(decodeData):decodeData);
    }
}
