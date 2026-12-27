package org.springblade.third.service.impl;

import com.google.common.collect.Maps;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.JwtUtils;
import org.springblade.common.utils.PasswordUtil;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.third.entity.ApplicationManager;
import org.springblade.im.third.enums.ActivityStatusCodeEnum;
import org.springblade.im.third.enums.ThirdCheckSignStatusCodeEnum;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserRealAuth;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.third.cache.ThirdAuthCacheManager;
import org.springblade.third.model.dto.ImAuthDTO;
import org.springblade.third.model.dto.LoginAuthDTO;
import org.springblade.third.model.dto.ThirdAuthDTO;
import org.springblade.third.model.enums.AppType;
import org.springblade.third.service.ApplicationManagerService;
import org.springblade.third.service.ThirdAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 用户支付订单
 *
 * @author Tyd
 * @date 2020/08/21 11:24
 */
@Slf4j
@Service
public class ThirdAuthServiceImpl implements ThirdAuthService {

    @Autowired
    private ApplicationManagerService applicationManagerService;
    @Autowired
    private IAppUserClient appUserClient;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private ThirdAuthCacheManager thirdAuthCacheManager;
    @Autowired
    private IFinanceClient financeClient;

	@Autowired
	private BladeStringRedis bladeStringRedis;

    private final static int ACCESS_TOKEN_EXPIRATION_TIME = 24 * 60 * 60;

    private final static int REFRESH_TOKEN_EXPIRATION_TIME = 7 * 24 * 60 * 60;

    @Override
    public Result authCode(ImAuthDTO imAuthDto) {

        String appId = imAuthDto.getAppId();

        String redirectUrl = imAuthDto.getRedirectUrl();

        String appType = StringUtils.defaultString(imAuthDto.getAppType(), AppType.APP.getValue());

        ApplicationManager application = applicationManagerService.getApplicationByAppId(appId);

        if (Objects.isNull(application)) {
            return Result.createFail("授權不匹配");
        }

        if (StringUtils.equalsIgnoreCase(AppType.WEB.getValue(), appType) && StringUtils.isNotBlank(redirectUrl)) {
			String[] domain = application.getDomain().split(",");
			Optional<String> match = Arrays.stream(domain).filter(item -> StringUtils.contains(redirectUrl, item)).findFirst();
			if (!match.isPresent()) {
                return Result.createFail("授權域名不匹配");
            }
        }

        String code = StringUtil.random(6);
        thirdAuthCacheManager.setThirdAuth(appId,imAuthDto.getUserId(),code);

        Map<String, String> result = Maps.newHashMap();
        result.put("appType", appType);
        if (StringUtils.equalsIgnoreCase(AppType.WEB.getValue(), appType)) {
            StringBuilder stringBuilder = new StringBuilder(redirectUrl);
            if(redirectUrl.contains("?")){
                stringBuilder.append("&code=" + code);
            }else{
                stringBuilder.append("?code=" + code);
            }
            stringBuilder.append("&state=" + imAuthDto.getState());
            result.put("redirectUrl", stringBuilder.toString());
        } else {
            result.put("authCode", code);
        }
        Map<String, Object> resultMap = Maps.newHashMap();
        resultMap.put("auth", result);
        return Result.createSuccessData(resultMap);
    }

    /**
     * 授權
     *
     * @param loginAuthDTO
     * @return
     */
    @Override
    public Result authorize(LoginAuthDTO loginAuthDTO) {
        String phone = loginAuthDTO.getPhone();
        String areaCode = loginAuthDTO.getAreaCode();
        String password = loginAuthDTO.getPassword();
        if (StringUtils.isBlank(phone)) {
            return Result.createFail("手機號不能為空");
        }
        if (StringUtils.isBlank(password)) {
            return Result.createFail("密碼不能為空");
        }
        phone = phone.replaceFirst("^0*", "");
		R<ImUser> imUser = appUserClient.findUserByPhone(areaCode + phone);
        if (!imUser.isSuccess()) {
			return Result.createFail("用戶不存在");
		}
		ImUser user = imUser.getData();
		int count = 0;
        String userId = user.getId().toString();
        String result = bladeStringRedis.hGet(RedisConstant.LOGIN_PWD_ERROR_COUNT, userId);
        if (StringUtils.isNotBlank(result)) {
            count = Integer.parseInt(result);
            if (count >= 5) {
                return Result.createFail("密碼錯誤多次,請一個小時後再試");
            }
        }
        if (!PasswordUtil.check(password, user.getPwd(), user.getSalt())) {
            count++;
            String key = RedisConstant.LOGIN_PWD_ERROR_COUNT + userId;
            bladeStringRedis.setEx(key, String.valueOf(count), TimeUnit.HOURS.toSeconds(1L));
            return Result.createFail("賬號或密碼不正確");
        }
        loginAuthDTO.getAuth().setUserId(user.getId());
        return authCode(loginAuthDTO.getAuth());
    }

    @Override
    public ApiResult getAccessToken(ThirdAuthDTO thirdAuthDTO) {

        String appId = thirdAuthDTO.getAppId();

        String authCode = thirdAuthDTO.getAuthCode();

        String secretKey = thirdAuthDTO.getSecretKey();

        if (StringUtils.isBlank(authCode)) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.AUTH_ERROR);
        }

        ApplicationManager application = applicationManagerService.getApplicationByAppId(appId);

        if (Objects.isNull(application)) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.AUTH_ERROR);
        }

        if (!StringUtils.equalsIgnoreCase(secretKey, application.getSecretKey())) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.SIGN_ERROR);
        }

        String userId = thirdAuthCacheManager.getThirdAuth(appId,authCode);

        if (StringUtils.isBlank(userId)) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.SIGN_FAIL_ERROR);
        }

        // 处理accessToken
        return getTokenAuth(appId, Long.parseLong(userId));
    }

    @Override
    public ApiResult checkAccessToken(ThirdAuthDTO thirdAuthDTO) {

        String appId = thirdAuthDTO.getAppId();

        String userId = thirdAuthDTO.getUid();

        String accessToken = thirdAuthDTO.getAccessToken();

        if (StringUtils.isAnyBlank(appId, accessToken, userId)) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.PARAM_ERROR);
        }

        return checkToken(Func.toLong(userId), accessToken, appId);
    }


    /**
     * 校驗
     *
     * @author Tyd
     * @date 2019/5/17 11:42
     */
    private ApiResult checkToken(Long userId, String accessToken, String appId) {

        String result = thirdAuthCacheManager.getAccessToken(appId,userId);

        if (StringUtils.isBlank(result) || ! StringUtils.equals(accessToken, result)) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.TOKEN_ERROR);
        }

        return ApiResult.data(0, true, "success");
    }

    @Override
    public ApiResult refreshAccessToken(ThirdAuthDTO thirdAuthDTO) {

        String refreshToken = thirdAuthDTO.getRefreshToken();

        String appId = thirdAuthDTO.getAppId();

        String uid = thirdAuthDTO.getUid();

        if (StringUtils.isAnyBlank(appId, uid, refreshToken)) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.PARAM_ERROR);
        }

		Long userId = Func.toLong(uid);

        String result = thirdAuthCacheManager.getRefreshToken(appId,userId);

        if (StringUtils.isBlank(result)) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.AUTH_EXPIRED);
        }

        if (! StringUtils.equals(refreshToken, result)) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.TOKEN_ERROR);
        }
        return getTokenAuth(appId, userId);

    }

    /**
     * 获取token
     *
     * @param appId
     * @param userId
     * @return
     */
    private ApiResult getTokenAuth(String appId, Long userId) {
        // 处理accessToken

        String accessToken = jwtUtils.generateToken(userId.toString(), ACCESS_TOKEN_EXPIRATION_TIME);

        thirdAuthCacheManager.addAccessToken(appId,userId,accessToken,ACCESS_TOKEN_EXPIRATION_TIME);

        // 处理refreshToken
        String refreshToken = jwtUtils.generateToken(userId.toString(), REFRESH_TOKEN_EXPIRATION_TIME);
        thirdAuthCacheManager.addRefreshToken(appId,userId,refreshToken,REFRESH_TOKEN_EXPIRATION_TIME);


        Map<String, String> params = Maps.newHashMap();
        params.put("access_token", accessToken);
        params.put("refresh_token", refreshToken);
        params.put("expires_in", String.valueOf(ACCESS_TOKEN_EXPIRATION_TIME));
        params.put("uid", userId.toString());
        params.put("app_id", appId);

		return ApiResult.data(params);
    }

    @Override
    public ApiResult getUserInfo(ThirdAuthDTO thirdAuthDTO) {

        String accessToken = thirdAuthDTO.getAccessToken();

        String uid = thirdAuthDTO.getUid();

        String appId = thirdAuthDTO.getAppId();

        if (StringUtils.isAnyBlank(appId, uid, accessToken)) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.PARAM_ERROR);
        }

		Long userId = Func.toLong(uid);

        ApiResult checkToken = checkToken(userId, accessToken, appId);

        if (!checkToken.isSuccess()) {
            return checkToken;
        }
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(user)) {
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.AUTH_USER_NOT_EXIST);
		}
		Map<String, Object> params = Maps.newHashMap();
        params.put("uid", userId);
        params.put("nick_name", user.getNickName());
        params.put("head_url", user.getHeadUrl());
        params.put("phone", user.getMobile());
		params.put("register_time", user.getCreateTime());
        params.put("balance", MoneyFormatUtils.toString(financeClient.getBalance(user.getId()).getData()));
		R<UserRealAuth> getUserRealAuth = appUserClient.getUserRealAuth(user.getId());
		int realAuth;
		if (getUserRealAuth.isSuccess()) {
			UserRealAuth userRealAuth = getUserRealAuth.getData();
			if (Objects.nonNull(userRealAuth) && ReviewStatus.SUCCESS.getCode().equals(userRealAuth.getStatus())) {
				realAuth = 1;
			} else {
				realAuth = 0;
			}
		} else {
			realAuth = 0;
		}
		params.put("realAuth", realAuth);
		return ApiResult.data(params);
    }

    /**
     * 获取用户信息
     *
     * @author Tyd
     * @date 2019/5/17 11:39
     */
    @Override
    public ApiResult getUserInfoByToken(ThirdAuthDTO thirdAuthDTO) {
        String accessToken = thirdAuthDTO.getAccessToken();
        if (StringUtils.isBlank(accessToken)) {
            return ApiResult.fail(ThirdCheckSignStatusCodeEnum.PARAM_ERROR);
        }
        Claims claim = jwtUtils.getClaimByToken(accessToken);
        if(claim == null || jwtUtils.isTokenExpired(claim.getExpiration())){
            return ApiResult.fail(ActivityStatusCodeEnum.AUTH_EXPIRED);
        }
        String userId = claim.getSubject();
        String tokenCache = bladeStringRedis.get(RedisConstant.APP_TOKEN + userId);
        if (StringUtils.isBlank(tokenCache) || !StringUtils.equals(accessToken, tokenCache)) {
            return ApiResult.fail(ActivityStatusCodeEnum.AUTH_EXPIRED);
        }
		ImUser user = PGTalkUserCache.getImUser(Long.parseLong(userId));
		if (Func.isEmpty(user)) {
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.AUTH_USER_NOT_EXIST);
		}
		Map<String, Object> params = Maps.newHashMap();
        params.put("uid", userId);
        params.put("nick_name", user.getNickName());
        params.put("head_url", user.getHeadUrl());
        params.put("phone", user.getMobile());
		params.put("register_time", user.getCreateTime());
        params.put("balance", MoneyFormatUtils.toString(financeClient.getBalance(user.getId()).getData()));
		R<UserRealAuth> getUserRealAuth = appUserClient.getUserRealAuth(user.getId());
		int realAuth;
		if (getUserRealAuth.isSuccess()) {
			UserRealAuth userRealAuth = getUserRealAuth.getData();
			if (Objects.nonNull(userRealAuth) && ReviewStatus.SUCCESS.getCode().equals(userRealAuth.getStatus())) {
				realAuth = 1;
			} else {
				realAuth = 0;
			}
		} else {
			realAuth = 0;
		}
		params.put("realAuth", realAuth);
		return ApiResult.data(params);
    }
}
