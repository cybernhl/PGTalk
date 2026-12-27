package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.Claims;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.user.TokenCacheManager;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.JwtUtils;
import org.springblade.common.utils.ResultCode;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.ThirdTransactionRecordMapper;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.entity.ThirdTransactionRecord;
import org.springblade.im.third.enums.ActivityStatusCodeEnum;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.third.enums.ThirdCheckSignStatusCodeEnum;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.third.cache.ThirdAuthCacheManager;
import org.springblade.third.model.dto.ThirdTransactionDTO;
import org.springblade.third.service.MerchantManagerService;
import org.springblade.third.service.ThirdTransactionRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * <p>
 * 第三方交易记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-04-09
 */
@Slf4j
@Service
public class ThirdTransactionRecordServiceImpl extends ServiceImpl<ThirdTransactionRecordMapper, ThirdTransactionRecord> implements ThirdTransactionRecordService {

    @Autowired
    private MerchantManagerService merchantManagerService;
    @Autowired
    private IFinanceClient financeClient;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private TokenCacheManager tokenCacheManager;
    @Autowired
    private ThirdAuthCacheManager thirdAuthCacheManager;

    /**
     * 保存交易记录
     * @param userId
     * @param tradeType
     * @return
     */
    private String saveThirdTransactionRecord(Long userId, Integer tradeType, Integer walletType, String description, String attach, BigDecimal amount, String mchId, String mchName, String transactionId) {
        String id = IdWorker.getTimeId();
        ThirdTransactionRecord thirdTransactionRecord = new ThirdTransactionRecord();
        thirdTransactionRecord.setId(id);
        thirdTransactionRecord.setUserId(userId);
        thirdTransactionRecord.setAmount(amount);
        thirdTransactionRecord.setDescription(description);
        thirdTransactionRecord.setTradeType(tradeType);
        thirdTransactionRecord.setWalletType(walletType);
        thirdTransactionRecord.setMchId(mchId);
        thirdTransactionRecord.setMchName(mchName);
        thirdTransactionRecord.setTransactionId(transactionId);
        thirdTransactionRecord.setAttach(attach);
        thirdTransactionRecord.setStatus(1);
        LocalDateTime now = LocalDateTime.now();
        thirdTransactionRecord.setCreateTime(now);
        thirdTransactionRecord.setUpdateTime(now);
        this.save(thirdTransactionRecord);
        return id;
    }

    @Override
	@GlobalTransactional
	@RedisLock(value = "ThirdTransactionLock:", param = "#dto.userId")
	public ApiResult thirdTransaction(ThirdTransactionDTO dto) {
        Long userId = dto.getUserId();
		Integer tradeType = dto.getTradeType();
		BigDecimal amount = dto.getAmount();
		String transactionId = dto.getTransactionId();
		String mchId = dto.getMchId();
		String description = dto.getDescription();
		String accessToken = dto.getAccessToken();
		String attach = dto.getAttach();
		Integer walletType = dto.getWalletType();
		boolean isOutlay = tradeType == -1;
		if (Objects.isNull(userId) || Objects.isNull(amount) || Objects.isNull(tradeType)) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}
		if (!(WalletAccountEnum.普通账户.getCode().equals(walletType) || WalletAccountEnum.商家账户.getCode().equals(walletType) || WalletAccountEnum.PT账户.getCode().equals(walletType))) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}
		if (StringUtils.isAnyBlank(transactionId, mchId, description, accessToken)) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(user)) {
			return ApiResult.fail(ActivityStatusCodeEnum.USER_NOT_EXIST);
		}
		MerchantManager merchantManager = merchantManagerService.getMerchantInfoByMchId(mchId);
		if (Objects.isNull(merchantManager)) {
			return ApiResult.fail(PayStatusCodeEnum.MCH_NOT_EXISTS);
		}
		// 是否开放扣点
		if (isOutlay && !merchantManager.getOpenReduce()) {
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.AUTH_ERROR);
		}
		// 是否开放加点
		if (!isOutlay && !merchantManager.getOpenAdd()) {
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.AUTH_ERROR);
		}
		amount =  MoneyFormatUtils.moneyFormatToBigDecimal(amount, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		if (BigDecimal.ZERO.compareTo(amount) >= 0) {
			return ApiResult.fail(ActivityStatusCodeEnum.MONEY_ERROR);
		}
		boolean checkToken = checkAccessToken(userId, mchId, accessToken);
		if (!checkToken) {
			return ApiResult.fail(ThirdCheckSignStatusCodeEnum.AUTH_EXPIRED);
		}
		WalletAccountEnum code = WalletAccountEnum.getEnumByCode(walletType);
		WalletAccountEnum targetWalletType;
		if (WalletAccountEnum.PT账户.getCode().equals(walletType)) {
			targetWalletType = WalletAccountEnum.PT账户;
		} else {
			targetWalletType = WalletAccountEnum.商家账户;
		}
		BigDecimal balance;
		if (isOutlay) {
			balance = financeClient.getBalance(userId, code).getData();
		} else {
			balance = financeClient.getBalance(merchantManager.getUserId(), targetWalletType).getData();
		}
		if (balance.compareTo(amount) < 0) {
			return ApiResult.fail(PayStatusCodeEnum.NOT_ENOUGH);
		}
		log.info("第三方应用交易[AppId:{}][应用:{}][交易描述:{}][交易属性:{}][金额:{}]开始执行交易", mchId, merchantManager.getName(), description, tradeType, amount);
		// 保存交易记录
		String orderNo = saveThirdTransactionRecord(userId, tradeType, walletType, description, attach, amount, mchId, merchantManager.getName(), transactionId);
		TransactionDTO transactionDTO = new TransactionDTO();
		if (isOutlay) {
			transactionDTO.setUserId(userId);
			transactionDTO.setDestId(merchantManager.getUserId());
			transactionDTO.setFromWalletType(walletType);
			transactionDTO.setDestWalletType(targetWalletType.getCode());
		} else {
			transactionDTO.setUserId(merchantManager.getUserId());
			transactionDTO.setDestId(userId);
			transactionDTO.setFromWalletType(targetWalletType.getCode());
			transactionDTO.setDestWalletType(walletType);
		}
		transactionDTO.setAmount(amount);
		transactionDTO.setContent(description);
		transactionDTO.setRecordId(orderNo);
		transactionDTO.setFromMoneyDirect(-1);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.第三方扣点.getCode());
		transactionDTO.setDestMoneyDirect(1);
		transactionDTO.setDestMoneyType(MoneyTypeEnum.第三方加点.getCode());
		R transaction = financeClient.transaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
		return ApiResult.data(orderNo, ResultCode.API_SUCCESS.getMessage());
	}

    /**
     * 校验凭证
     * @param userId
     * @param appId
     * @param token
     * @return
     */
    private boolean checkAccessToken(Long userId, String appId, String token) {
        try {
            Claims claims = jwtUtils.getClaimByToken(token);
            if(claims == null || jwtUtils.isTokenExpired(claims.getExpiration())){
                return false;
            }
            String appToken = tokenCacheManager.getAppToken(claims.getSubject());
            String accessToken = thirdAuthCacheManager.getAccessToken(appId, userId);
            if ((StringUtils.isBlank(appToken) && StringUtils.isBlank(accessToken)) || (!StringUtils.equals(token, appToken) && !StringUtils.equals(token,accessToken))) {
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("第三方交易鉴权失败：{}", e.getMessage(), e);
        }
        return false;
    }
}
