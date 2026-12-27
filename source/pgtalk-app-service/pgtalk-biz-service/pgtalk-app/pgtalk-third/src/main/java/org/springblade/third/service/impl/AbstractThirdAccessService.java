package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.Result;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.dto.OrderDTO;
import org.springblade.im.finance.entity.RechargeRecord;
import org.springblade.im.finance.enums.ThirdType;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserAuths;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.im.user.feign.IUserThirdAuthClient;
import org.springblade.system.cache.ParamCache;
import org.springblade.third.config.third.ThirdAuthConfig;
import org.springblade.third.model.vo.ExchangeRateResult;
import org.springblade.third.service.ThirdAccessService;
import org.springblade.third.utils.XsteamUtil;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * 第三方接入抽象类
 *
 * @author Tyd
 * @date 2020/3/12 11:05
 */
@Slf4j
public abstract class AbstractThirdAccessService implements ThirdAccessService {

    @Autowired
    private IAppUserClient appUserClient;

	@Autowired
	private IUserThirdAuthClient userThirdAuthClient;

    @Autowired
    private ThirdAuthConfig thirdAuthConfig;

    @Autowired
    private IFinanceClient financeClient;

    @Override
	@RedisLock(value = "CurrencyExchange:", param = "#orderDTO.userId")
    public Result exchange(OrderDTO orderDTO) {

		Long userId = orderDTO.getUserId();

		ThirdType thirdType = ThirdType.valueOf(orderDTO.getType().toUpperCase());
		if (Objects.isNull(thirdType)) {
			return Result.createFail(TipConstant.ERROR);
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}

		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId, orderDTO.getType());
		if (!userThirdAuth.isSuccess()) {
			return Result.createFail(TipConstant.BIND_FAILED);
		}

		UserAuths auths = userThirdAuth.getData();

		BigDecimal amount = orderDTO.getAmount();
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}

		String exchangeConfig = ParamCache.getValue(SysConfigEnum.系统货币.getCode());
		if (Func.isBlank(exchangeConfig)) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}

		R validatePayPwd = appUserClient.validatePayPwd(userId, orderDTO.getPayPwd());
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(),  Kv.create().set("info", validatePayPwd.getMsg()));
		}

                /*if (StringUtils.isBlank(orderDTO.getCode()) && validatePayPwd) {
                    return Result.createSimpleSuccess(2, "成功，校验验证码");
                }

                String mobileKey = SmsUtil.getMobileKey(user.getMobile(), SmsType.充值.getCode());
                if (!smsService.equalValidate(mobileKey, orderDTO.getCode())) {
                    return Result.createFail("验证码不正确！");
                }*/

		String currency = orderDTO.getCurrency();

		// 汇率
		BigDecimal exchangeRate = processingExchangeRate(currency);

		// 最终金额
		BigDecimal totalMoney = amount.divide(exchangeRate, 2, RoundingMode.valueOf(BigDecimal.ROUND_UP));

		Result responseData = subMoney(userId, currency, totalMoney);

		if (responseData.getCode() != 1) {
			return responseData;
		}

		JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(responseData.getData()));

		String transactionId = jsonObject.getString("transaction_Id");

		BigDecimal balance = financeClient.getBalance(userId).getData();

		String remark = String.format("%s充值：扣除 %s %s", thirdType.getValue(), totalMoney.toPlainString(), currency);

		// 保存充值记录表
		RechargeRecord rechargeRecord = new RechargeRecord();
		rechargeRecord.setUserId(userId);
		rechargeRecord.setAmount(amount);
		rechargeRecord.setMoney(totalMoney);
		rechargeRecord.setExchangeRate(exchangeRate);
		rechargeRecord.setSource(orderDTO.getType());
		rechargeRecord.setRemark(remark);
		rechargeRecord.setSourceId(auths.getIdentifier());
		rechargeRecord.setTransactionId(transactionId);
		rechargeRecord.setCurrency(currency);
		rechargeRecord.setInitBalance(balance);
		rechargeRecord.setCurrentBalance(balance.add(amount));
		rechargeRecord.setStatus(1);
		rechargeRecord.setCreateTime(System.currentTimeMillis());
		rechargeRecord.setUpdateTime(System.currentTimeMillis());

		R rechargeTransaction = financeClient.rechargeTransaction(rechargeRecord);
		if (!rechargeTransaction.isSuccess()) {
			log.error("第三方充值失败==={}", rechargeTransaction.getMsg());
			throw new ServiceException(rechargeTransaction.getMsg());
		}
		return Result.createSimpleSuccess(TipConstant.RECHARGE_SUCCESS);
	}

    /**
     * 处理汇率
     *
     * @author Tyd
     * @date 2020/3/18 20:13
     */
    @Override
    public BigDecimal processingExchangeRate(String currency) {

        String exchangeRateConfig = ParamCache.getValue(SysConfigEnum.EZP汇率.getCode());

        if (Func.isBlank(exchangeRateConfig)) {
            throw new RuntimeException("汇率获取异常");
        }

        BigDecimal exchangeRate;

        if (StringUtils.equalsIgnoreCase(currency, "HKT")) {

            String url = thirdAuthConfig.getFbs_exchangeRateUrl();

			Map<String, Object> params = Maps.newHashMap();
			params.put("AppToken", thirdAuthConfig.getFbs_RequestToken());
			params.put("GUID", UUID.randomUUID().toString());

            String sendPost = HttpUtil.post(url, params);

            ExchangeRateResult exchangeRateResult = (ExchangeRateResult) XsteamUtil.toBean(ExchangeRateResult.class, sendPost);

            if (Objects.isNull(exchangeRateResult)) {
                throw new RuntimeException("汇率获取异常");
            }

            List<ExchangeRateResult.ExchangeRate> exchangeRateList = exchangeRateResult.getRateList();

            ExchangeRateResult.ExchangeRate fbsExchangeRate = exchangeRateList.stream().filter(item -> StringUtils.equalsIgnoreCase(item.getCurrencyType(), "NTD")).findFirst().get();

            exchangeRate = fbsExchangeRate.getRateOut().multiply(new BigDecimal(exchangeRateConfig));

        } else {
            exchangeRate = new BigDecimal(exchangeRateConfig);
        }

        return exchangeRate;
    }
}
