package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.third.enums.ThirdAuthType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserAuths;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.im.user.feign.IUserThirdAuthClient;
import org.springblade.system.cache.ParamCache;
import org.springblade.third.model.dto.ThirdOperateDTO;
import org.springblade.third.service.CqHaircutApiService;
import org.springblade.third.service.GameRechargeRecordService;
import org.springblade.third.service.MerchantManagerService;
import org.springblade.third.service.ThirdApiService;
import org.springblade.third.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

/**
 * @author Tyd
 * @date 2021/04/12 18:09
 */
@Service
public class CqHaircutServiceImpl implements ThirdApiService {

    @Autowired
    private IAppUserClient appUserClient;
	@Autowired
	private IUserThirdAuthClient userThirdAuthClient;
    @Autowired
    private CqHaircutApiService cqHaircutApiService;
    @Autowired
    private IFinanceClient financeClient;
    @Autowired
    private MessageFactory msgFactory;
    @Autowired
    private ProducerManger producerManger;
    @Autowired
    private MerchantManagerService merchantManagerService;
    @Autowired
    private GameRechargeRecordService gameRechargeRecordService;
    @Autowired
	private IAppUserClient userClient;

    @Override
    public String getType() {
        return ThirdAuthType.cq.name();
    }

    @Override
	@GlobalTransactional
    public Result userBind(Long userId, ThirdOperateDTO thirdOperateDTO) {
        if (StringUtils.isAnyBlank(thirdOperateDTO.getAccount())) {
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
		String account = thirdOperateDTO.getAccount();
        ApiResult bind = cqHaircutApiService.isExistUser(account);
        if (!bind.isSuccess()) {
            return Result.createFail(bind.getMsg());
        }
		userThirdAuthClient.bindUserAuth(userId, getType(), account, account, "");
        return Result.createSimpleSuccess(TipConstant.BIND_SUCCESS);
    }

    @Override
	@GlobalTransactional
    public Result userUnBind(Long userId) {
		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId, getType());
		if (!userThirdAuth.isSuccess()) {
			return Result.createFail(TipConstant.BIND_FAILED);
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
		ApiResult getBalance = cqHaircutApiService.getBalance(auths.getIdentifier());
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
		String payPassword = thirdOperateDTO.getPayPassword();
		if (StringUtils.isBlank(payPassword)) {
			return Result.createFail(TipConstant.PAY_PWD_EMPTY);
		}
		if (amount.intValue() % 100 != 0) {
			return Result.createFail("儲值金額必須是100的倍數");
		}
		if (amount.compareTo(new BigDecimal("1000")) > 0) {
			return Result.createFail("單次最高充值金額1000");
		}
		R validatePayPwd = appUserClient.validatePayPwd(userId, thirdOperateDTO.getPayPassword());
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId, authType);
		if (!userThirdAuth.isSuccess()) {
			return Result.createFail(TipConstant.UN_AUTHORIZED);
		}
		UserAuths auths = userThirdAuth.getData();
		String sysConfig = ParamCache.getValue(SysConfigEnum.CQ理发商户号.getCode());
		if (Func.isBlank(sysConfig)) {
			return Result.createFail(TipConstant.CONFIGURATION_ERROR);
		}
		MerchantManager merchantManager = merchantManagerService.getMerchantInfoByMchId(sysConfig);
		if (Objects.isNull(merchantManager)) {
			return Result.createFail(PayStatusCodeEnum.MCH_NOT_EXISTS.getMessage());
		}
		BigDecimal balance = financeClient.getBalance(userId).getData();
		if (balance.compareTo(amount) < 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		String remark = String.format("CQ理髮儲值扣除:%s", MoneyFormatUtils.toString(amount));
		String transactionId = IdWorker.getIdStr();
		ApiResult recharge = cqHaircutApiService.recharge(auths.getIdentifier(), transactionId, amount);
		if (!recharge.isSuccess()) {
			return Result.createFail(recharge.getMsg());
		}
		String content = "CQ理髮儲值";

		// 保存充值记录
		Long rechargeRecord = gameRechargeRecordService.saveRechargeRecord(content, userId, merchantManager.getUserId(), amount, amount, amount, BigDecimal.ZERO, merchantManager.getMchId(), recharge.getData().toString(), remark);

		TransactionDTO transactionDTO = new TransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(merchantManager.getUserId());
		transactionDTO.setAmount(amount);
		transactionDTO.setContent(content);
		transactionDTO.setRecordId(rechargeRecord.toString());
		transactionDTO.setFromMoneyDirect(-1);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.理髮充值支付.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyDirect(1);
		transactionDTO.setDestMoneyType(MoneyTypeEnum.理髮充值收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.商家账户.getCode());
		R transaction = financeClient.transaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isNotEmpty(user)) {
			ImMessage msg =  msgFactory.consumeNotice(user, 1, amount);
			producerManger.sendForwardAndStoreMsg(msg, userId);
		}

		return Result.createSimpleSuccess(TipConstant.SUCCESSFULLY_RECHARGE);
	}

}
