package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.RechargeRecord;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.third.enums.ThirdAuthType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserAuths;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.im.user.feign.IUserThirdAuthClient;
import org.springblade.system.cache.ParamCache;
import org.springblade.third.config.duowallet.DouWalletConfig;
import org.springblade.third.model.dto.ThirdOperateDTO;
import org.springblade.third.service.DouWalletApiService;
import org.springblade.third.service.ThirdApiService;
import org.springblade.third.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @author Tyd
 * @date 2021/03/04 15:08
 */
@Slf4j
@Service
public class DouWalletServiceImpl implements ThirdApiService {

	@Autowired
	private IUserThirdAuthClient userThirdAuthClient;
    @Autowired
    private DouWalletApiService douWalletApiService;
	@Autowired
	private IFinanceClient financeClient;
    @Autowired
    private MessageFactory msgFactory;
    @Autowired
    private ProducerManger producerManger;
    @Autowired
    private DouWalletConfig douWalletConfig;
    @Autowired
	private IAppUserClient userClient;

    @Override
    public String getType() {
        return ThirdAuthType.dw.name();
    }

    @Override
	@GlobalTransactional
    public Result userBind(Long userId, ThirdOperateDTO thirdOperateDTO) {
        if (StringUtils.isAnyBlank(thirdOperateDTO.getAccount(), thirdOperateDTO.getAuthCode())) {
            return Result.createFail(TipConstant.INCOMPLETE_INFORMATION);
        }
		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId, getType());
		if (userThirdAuth.isSuccess()) {
			return Result.createFail(TipConstant.BIND_FAILED);
		}
		R<UserAuths> otherAccount = userThirdAuthClient.getUserThirdAuthByUid(getType(), thirdOperateDTO.getAccount());
		if (otherAccount.isSuccess()) {
			return Result.createFail(TipConstant.ACCOUNT_HAS_BEEN_BOUND);
		}
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		Result bind = douWalletApiService.bind(userId, user.getMobile(), thirdOperateDTO.getAccount(), thirdOperateDTO.getAuthCode());
        if (!bind.isSuccess()) {
            return Result.createFail(bind.getMsg());
        }
        String token = bind.getData().toString();
		userThirdAuthClient.bindUserAuth(userId, getType(), token, thirdOperateDTO.getAccount(), thirdOperateDTO.getAuthCode());
        return Result.createSimpleSuccess(TipConstant.BIND_SUCCESS);
    }

    @Override
	@GlobalTransactional
    public Result userUnBind(Long userId) {
		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId, getType());
		if (!userThirdAuth.isSuccess()) {
			return Result.createFail(TipConstant.BIND_FAILED);
		}
		UserAuths auths = userThirdAuth.getData();
		Result unBind = douWalletApiService.unBind(auths.getIdentifier());
        if (!unBind.isSuccess()) {
            return Result.createFail(unBind.getMsg());
        }
		userThirdAuthClient.unBindUserAuth(userId, getType());
        return Result.createSimpleSuccess(TipConstant.UNBIND_SUCCESS);
    }

    @Override
    public Result getBalance(Long userId) {
		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId, getType());
		if (!userThirdAuth.isSuccess()) {
			return Result.createFail(TipConstant.BIND_FAILED);
		}
		UserAuths auths = userThirdAuth.getData();
		Result getBalance = douWalletApiService.getBalance(auths.getIdentifier());
        if (!getBalance.isSuccess()) {
            return Result.createFail(getBalance.getMsg());
        }
		Map<String, Object> resultMap = Maps.newHashMap();
		resultMap.put("balance", getBalance.getData());
		resultMap.put("account", auths.getAccount());
		return Result.createSuccessData(resultMap);
    }

    @Override
	@GlobalTransactional
	public Result recharge(Long userId, ThirdOperateDTO thirdOperateDTO) {
		String authType = getType();
		BigDecimal amount = thirdOperateDTO.getAmount();
		if (BigDecimal.ZERO.compareTo(amount) >= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		if (StringUtils.isBlank(thirdOperateDTO.getPayPassword())) {
			return Result.createFail(TipConstant.PAY_PWD_EMPTY);
		}
		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId, authType);
		if (!userThirdAuth.isSuccess()) {
			return Result.createFail(TipConstant.BIND_FAILED);
		}
		UserAuths auths = userThirdAuth.getData();
		String value = ParamCache.getValue(SysConfigEnum.DC汇率.getCode());
		if (StringUtils.isBlank(value)) {
			return Result.createFail(TipConstant.CONFIGURATION_ERROR);
		}
		BigDecimal exchangeRate = new BigDecimal(value);
		// 最终金额
		BigDecimal realAmount = MoneyFormatUtils.div(amount, exchangeRate, MoneyFormatUtils.DEF_DIV_SCALE);
		if (BigDecimal.ZERO.compareTo(amount) >= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		String remark = "購買PGP";
		String transactionId = IdWorker.getIdStr();
		Result withdraw = douWalletApiService.withdraw(auths.getIdentifier(), remark, transactionId, thirdOperateDTO.getPayPassword(), realAmount);
		if (!withdraw.isSuccess()) {
			return Result.createFail(withdraw.getMsg());
		}
		remark = String.format("多多錢包購買PGP扣除:%s%s,到賬:%sPGP", MoneyFormatUtils.toString(realAmount), douWalletConfig.getCurrencyId(), MoneyFormatUtils.toString(amount));
		BigDecimal balance = financeClient.getBalance(userId).getData();
		// 保存充值记录表
		RechargeRecord rechargeRecord = new RechargeRecord();
		rechargeRecord.setTransactionId(transactionId);
		rechargeRecord.setUserId(userId);
		rechargeRecord.setAmount(realAmount);
		rechargeRecord.setMoney(amount);
		rechargeRecord.setExchangeRate(exchangeRate);
		rechargeRecord.setSource(authType);
		rechargeRecord.setRemark(remark);
		rechargeRecord.setSourceId(auths.getIdentifier());
		rechargeRecord.setHandlingFee(BigDecimal.ZERO);
		rechargeRecord.setCurrency(douWalletConfig.getCurrencyId());
		rechargeRecord.setInitBalance(balance);
		rechargeRecord.setCurrentBalance(balance.add(realAmount));
		rechargeRecord.setStatus(1);
		rechargeRecord.setCreateTime(System.currentTimeMillis());
		rechargeRecord.setUpdateTime(System.currentTimeMillis());
		R rechargeTransaction = financeClient.rechargeTransaction(rechargeRecord);
		if (!rechargeTransaction.isSuccess()) {
			log.error("多多钱包充值失败==={}", rechargeTransaction.getMsg());
			throw new ServiceException(rechargeTransaction.getMsg());
		}
		// 充值通知
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isNotEmpty(user)) {
			ImMessage msg =  msgFactory.rechargeNotice(userId, authType, realAmount, user);
			producerManger.sendForwardAndStoreMsg(msg, userId);
		}
		return Result.createSimpleSuccess(TipConstant.SUCCESSFULLY_RECHARGE);
	}
}
