/**
 * Copyright (c) 2016-2019 人人开源 All rights reserved.
 * <p>
 * https://www.renren.io
 * <p>
 * 版权所有，侵权必究！
 */

package org.springblade.third.common.sign.aspect;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.ResultCode;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.entity.ApplicationManager;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.enums.ThirdCheckSignStatusCodeEnum;
import org.springblade.third.common.sign.annotation.ThirdSign;
import org.springblade.third.model.dto.CommonRequestDTO;
import org.springblade.third.model.enums.AuthType;
import org.springblade.third.model.vo.ThirdAuthVO;
import org.springblade.third.service.ApplicationManagerService;
import org.springblade.third.service.MerchantManagerService;
import org.springblade.third.utils.ApiUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 第三方签名，切面处理类
 *
 * @author Tyd
 * @date 2019/5/10 16:07
 */
@Aspect
@Slf4j
@Component
public class ThirdSignAspect {

    @Autowired
    private ApplicationManagerService applicationManagerService;

    @Autowired
    private MerchantManagerService merchantManagerService;

	@Autowired
	private BladeStringRedis bladeStringRedis;

    @Around("@annotation(thirdSign)")
    public Object around(ProceedingJoinPoint point, ThirdSign thirdSign) throws Throwable {
        CommonRequestDTO commonRequestDTO = null;
        for (Object arg : point.getArgs()) {
            if (arg instanceof CommonRequestDTO) {
                commonRequestDTO = (CommonRequestDTO) arg;
                break;
            }
        }
        if (Objects.isNull(commonRequestDTO) || Func.isEmpty(commonRequestDTO.getApp_Id())) {
            return ApiResult.fail("參數不正確");
        }
        String appId = commonRequestDTO.getApp_Id();
        AuthType authType = thirdSign.type();
        ThirdAuthVO thirdAuthVO = chooseAuthorization(appId, authType);
        if (Objects.isNull(thirdAuthVO)) {
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.AUTH_ERROR);
        }
        // 私钥
        String secretKey = thirdAuthVO.getSecretKey();

        // 数据体私钥
        String dataKey = thirdAuthVO.getDataKey();

        boolean aesNew;

        if (Objects.nonNull(thirdAuthVO.getAesNew())) {
            aesNew = thirdAuthVO.getAesNew() == 1;
        } else {
            aesNew = thirdSign.aesNew();
        }
        //校验签名
        ApiResult checkSign = checkSign(dataKey, secretKey, commonRequestDTO, aesNew);
        if (checkSign.isSuccess() && Func.isNotEmpty(checkSign.getData())) {
            Object result = point.proceed(new Object[]{checkSign.getData()});
            return returnSign(dataKey, result, aesNew);
        }
        return checkSign;
    }

    /**
     * 选择授权
     *
     * @param appId
     * @return
     */
    public ThirdAuthVO chooseAuthorization(String appId, AuthType authType) {
        switch (authType) {
            case APPLICATION:
                ApplicationManager application = applicationManagerService.getApplicationByAppId(appId);
                return Optional.ofNullable(application).map(item -> new ThirdAuthVO(item.getAppId(), item.getDataKey(), item.getSecretKey(), item.getAesNew())).orElse(null);
            case MERCHANT:
                MerchantManager merchant = merchantManagerService.getMerchantInfoByMchId(appId);
                return Optional.ofNullable(merchant).map(item -> new ThirdAuthVO(item.getMchId(), item.getDataKey(), item.getSecretKey(), item.getAesNew())).orElse(null);
            default:
                return null;
        }
    }

    /**
     * 返回签名
     *
     * @author Tyd
     * @date 2019/5/16 17:54
     */
    public Object returnSign(String dataKey, Object result, boolean aesNew) {

        if(null != result){
            ApiResult dto = (ApiResult) result;
            if (!dto.isSuccess()) {
                return dto;
            }
			String data;
			if (dto.getData() instanceof String) {
				data = dto.getData().toString();
			} else {
				data = Func.toJson(dto.getData());
			}
			String inputData = ApiUtils.encodeData(dataKey, data, aesNew);

            return ApiResult.data(inputData);
        }
		return ApiResult.success(ResultCode.API_SUCCESS);
    }


    /**
     * 检查签名
     *
     * @author Tyd
     * @date 2019/5/14 9:03
     */
    public ApiResult checkSign(String dataKey, String secretKey, CommonRequestDTO commonRequestDTO, boolean aesNew) {

        String appId = commonRequestDTO.getApp_Id();

        String nonce = commonRequestDTO.getNonce();

        String timestamp = commonRequestDTO.getTimestamp();

        String inputData = commonRequestDTO.getInput_Data();

        String signature = commonRequestDTO.getSignature();

        log.info("请求数据====={}", JSONObject.toJSONString(commonRequestDTO));

        if (StringUtils.isAnyBlank(nonce, appId, timestamp, inputData, signature)) {
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.PARAM_ERROR);

		}

        // 检验随机数
        ApiResult checkNonce = checkNonce(appId, nonce, timestamp);
        if (!checkNonce.isSuccess()) {
            log.error("[appId = {}]检验随机数失败 [nonce = {}] [timestamp = {}]", appId, nonce, timestamp);
            return checkNonce;
        }

        // 检验时间戳
        ApiResult checkSignTime = checkSignTime(timestamp);
        if (!checkSignTime.isSuccess()) {
            log.error("[appId = {}]检验时间戳失败 [nonce = {}] [timestamp = {}]", appId, nonce, timestamp);
            return checkSignTime;
        }

        // 调整签名顺序
        Map<String, String> stringMap = adjustSignatureOrder(commonRequestDTO);

        // 验证签名
        boolean checkSignature = ApiUtils.checkSignature(secretKey, stringMap);

        if (!checkSignature) {
            log.error("[appId = {}]签名异常:{}", commonRequestDTO.getApp_Id(),JSONObject.toJSONString(commonRequestDTO));
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.SIGN_ERROR);
		}
        String data = ApiUtils.decodeData(dataKey, inputData, aesNew);
        if (StringUtils.isBlank(data)) {
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.SIGN_ERROR);
		}
        commonRequestDTO.setInput_Data(data);
        return ApiResult.data(commonRequestDTO);
    }

    /**
     * 调整签名顺序
     *
     * @author Tyd
     * @date 2019/5/15 15:45
     */
    private Map<String, String> adjustSignatureOrder(CommonRequestDTO commonRequestDTO) {
        Map<String, String> params = Maps.newTreeMap();
        params.put("App_Id", commonRequestDTO.getApp_Id());
        params.put("Input_Data", commonRequestDTO.getInput_Data());
        params.put("nonce", commonRequestDTO.getNonce());
        params.put("timestamp", commonRequestDTO.getTimestamp());
        params.put("signature", commonRequestDTO.getSignature());
        return params;
    }

    /**
     * 检查随机数
     *
     * @author Tyd
     * @date 2019/5/14 9:03
     */
    public ApiResult checkNonce(String appId, String nonce, String timestamp) {

        String key = "ThirdKey:" + appId + ":" + nonce + ":" + timestamp;

        String result = bladeStringRedis.get(key);

        if (StringUtils.isNotBlank(result)) {
            log.error("签名已失效！！");
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.SIGN_FAIL_ERROR);

		}

        // 过期时间  秒
        long expirationTime = 300;

		bladeStringRedis.setEx(key, nonce, expirationTime);

		return ApiResult.success(ResultCode.API_SUCCESS);
    }

    /**
     * 校验时间戳
     *
     * @author Tyd
     * @date 2019/5/15 11:42
     */
    private ApiResult checkSignTime(String timestamp) {

        // 是否校验时间戳
        /*Boolean checkTimestamp = Boolean.valueOf(sysConfigService.getValue(GlobalParameterEnum.是否校验时间戳.getCode()));

        if (! checkTimestamp) {
            return R.ok();
        }*/

        // 过期时间  秒
        int expirationTime = 300;

        if (StringUtils.isBlank(timestamp)) {
            log.error("----鉴权时间戳缺失----");
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.TIMESTAMP_ERROR);
		}

        // 统一都传毫秒
        long currentTime = System.currentTimeMillis() / 1000;

        long requestTime = 0;

        try {
            requestTime = Long.parseLong(timestamp);
        } catch (NumberFormatException e) {
            log.error("{}-鉴权时间戳错误 timestamp:{}", 102, timestamp);
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.TIMESTAMP_ERROR);
		}

        if (Math.abs(currentTime - requestTime) > expirationTime) {
            log.error("{}-签名已过期，服务器当前时间:{}", 103, currentTime);
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.SIGN_EXPIRED_ERROR);
		}

        return ApiResult.success(ResultCode.API_SUCCESS);
    }

}
