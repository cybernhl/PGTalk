package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.common.utils.ResultCode;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.GameRechargeRecordMapper;
import org.springblade.im.third.entity.GameRechargeRecord;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.enums.ActivityStatusCodeEnum;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.third.model.dto.ThirdGameRechargeDTO;
import org.springblade.third.service.GameRechargeRecordService;
import org.springblade.third.service.MerchantManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * <p>
 * 游戏充值记录表 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-31
 */
@Service
public class GameRechargeRecordServiceImpl extends ServiceImpl<GameRechargeRecordMapper, GameRechargeRecord> implements GameRechargeRecordService {
    @Autowired
    private IAppUserClient appUserClient;
    @Autowired
    private MerchantManagerService merchantManagerService;
    @Autowired
    private IFinanceClient financeClient;

    @Override
    public Long saveRechargeRecord(String description, Long userId, Long businessId, BigDecimal money, BigDecimal amount, BigDecimal realAmount, BigDecimal handlingFee, String mchId, String transactionId, String remark) {
        GameRechargeRecord gameRechargeRecord = new GameRechargeRecord();
        gameRechargeRecord.setUserId(userId);
        gameRechargeRecord.setDescription(description);
        gameRechargeRecord.setMoney(money);
        gameRechargeRecord.setAmount(amount);
        gameRechargeRecord.setRealAmount(realAmount);
        gameRechargeRecord.setHandlingFee(handlingFee);
        gameRechargeRecord.setMchId(mchId);
        gameRechargeRecord.setBusinessId(businessId);
        gameRechargeRecord.setTransactionId(transactionId);
        gameRechargeRecord.setStatus(1);
        gameRechargeRecord.setRemark(remark);
        LocalDateTime now = LocalDateTime.now();
        gameRechargeRecord.setCreateTime(now);
        gameRechargeRecord.setUpdateTime(now);
        this.save(gameRechargeRecord);
        return gameRechargeRecord.getId();
    }

    /**
     * 游戏充值
     * @param dto
     * @return
     */
    @Override
	@GlobalTransactional
	@RedisLock(value = "GameRechargeLock:", param = "#dto.userId")
	public ApiResult gameRecharge(ThirdGameRechargeDTO dto) {
		if (Objects.isNull(dto.getUserId()) || Objects.isNull(dto.getAmount()) || Objects.isNull(dto.getMoney())
			|| StringUtils.isBlank(dto.getTransactionId()) || Objects.isNull(dto.getHandlingFee())
			|| Objects.isNull(dto.getRealAmount()) || StringUtils.isBlank(dto.getMchId())) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}
		BigDecimal realAmount = dto.getRealAmount();
		Long userId = dto.getUserId();
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(user)) {
			return ApiResult.fail(TipConstant.USER_NOT_EXIT);
		}
		MerchantManager merchantManager = merchantManagerService.getMerchantInfoByMchId(dto.getMchId());
		if (Objects.isNull(merchantManager)) {
			return ApiResult.fail(PayStatusCodeEnum.MCH_NOT_EXISTS);
		}
		if (Objects.isNull(realAmount) || BigDecimal.ZERO.compareTo(realAmount) >= 0) {
			return ApiResult.fail(PayStatusCodeEnum.NOT_ENOUGH);
		}
		BigDecimal balance = financeClient.getBalance(userId).getData();
		if (balance.compareTo(realAmount) < 0) {
			return ApiResult.fail(ActivityStatusCodeEnum.INSUFFICIENT_BALANCE_ERROR);
		}
		String content = merchantManager.getName() + "-遊戲充值";
		// 保存游戏充值记录
		Long rechargeRecord = saveRechargeRecord(content, userId, merchantManager.getUserId(), dto.getMoney(), dto.getAmount(), realAmount, dto.getHandlingFee(), merchantManager.getMchId(), dto.getTransactionId(), dto.getRemark());

		TransactionDTO transactionDTO = new TransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(merchantManager.getUserId());
		transactionDTO.setAmount(realAmount);
		transactionDTO.setContent(content);
		transactionDTO.setRecordId(rechargeRecord.toString());
		transactionDTO.setFromMoneyDirect(-1);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.游戏充值支付.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyDirect(1);
		transactionDTO.setDestMoneyType(MoneyTypeEnum.游戏充值收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.商家账户.getCode());
		R transaction = financeClient.transaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}

		return ApiResult.success(ResultCode.API_SUCCESS);
	}
}
