package org.springblade.finance.virtualaccount.handle;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.constant.RedisLockDefaultConstant;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.tool.utils.Exceptions;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.vo.YxBankResponse;
import org.springblade.finance.service.IDiamondPurchaseRecordService;
import org.springblade.finance.service.LineRechargeRecordService;
import org.springblade.finance.service.TransferBankService;
import org.springblade.common.utils.NumberUtils;
import org.springblade.finance.virtualaccount.PayConfig;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.entity.TransferBank;
import org.springblade.im.finance.enums.BankAccountType;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 阳信虚拟账号生成
 *
 * @author Tyd
 * @date 2020/12/22 16:59
 */
@Slf4j
@Service("yxVirtualAccountService")
public class YxVirtualAccountService extends VirtualAccountAbstractService {

    @Autowired
    private LineRechargeRecordService lineRechargeRecordService;

    @Autowired
    private RedisLockClient redisLockClient;

    @Autowired
    private TransferBankService transferBankService;

    @Autowired
    private IAppUserClient appUserClient;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private IDiamondPurchaseRecordService recordService;

    private int multiplier = 11;

    private int middleNumber = 37;

    @Override
    public BankAccountType getType() {
        return BankAccountType.YX;
    }

    @Override
    public String getOrderKey() {
        return PayConfig.ORDER_CACHE_KEY + getType().name();
    }

    public String getOrderNum() {
        String key = getOrderKey();
        Long value = bladeStringRedis.incr(key);
        return NumberUtils.format(multiplier, value);
    }

    @Override
    public String getFinalOrderNo(String identificationCode, int payMoney) {
        if (StringUtils.isBlank(identificationCode)) {
            return "";
        }
        String orderNo = getOrderNum();
        String orderId = identificationCode + orderNo;
        int count = 1;
        int realNum = 0;
        for (int i = 0; i < orderId.length(); i++) {
            int result = Integer.parseInt(String.valueOf(orderId.charAt(i)));
            if (i == 10) {
                realNum += (multiplier - result) * middleNumber;
            } else {
                realNum += (multiplier - result) * count;
            }
            count++;
        }
        int checkNum = realNum % multiplier;
        String finalCheckNum = String.valueOf(checkNum);
        finalCheckNum = finalCheckNum.substring(finalCheckNum.length() - 1);
        StringBuilder builder = new StringBuilder(orderId);
        // 移除第五位
        builder.deleteCharAt(4);
        // 不上检核码
        builder.insert(4, finalCheckNum);
        return builder.toString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result callback(String params) {
        YxBankResponse response = JSONObject.parseObject(params, YxBankResponse.class);
        String accNo = response.getSeq();
        if (StringUtils.isBlank(accNo)) {
            return Result.fail("虚拟账号不存在");
        }
		String lockName = "processLineRecharge:" + accNo;
		long waitTime = RedisLockDefaultConstant.WAIT_TIME;
		long leaseTime = RedisLockDefaultConstant.LEASE_TIME;
		TimeUnit timeUnit = RedisLockDefaultConstant.TIMEUNIT;
        LockType lockType = LockType.FAIR;
        try {
        	boolean tryLock = redisLockClient.tryLock(lockName, lockType, waitTime, leaseTime, timeUnit);
        	if (tryLock) {
				LineRechargeRecord record = lineRechargeRecordService.getLineRechargeByFlowNo(accNo, 0);
				if (record != null) {
					processPGP(record, response,params,accNo);
				}
				DiamondPurchaseRecord diamondPurchaseRecord = recordService.getRecordByTransactionId(accNo);
				if(diamondPurchaseRecord != null) {
					processDiamond(diamondPurchaseRecord,response,accNo);
				}
				return Result.fail("订单不存在");
			}
        } catch (InterruptedException e) {
        	throw Exceptions.unchecked(e);
        } finally {
        	redisLockClient.unLock(lockName, lockType);
        }
		return Result.fail("處理失敗");
    }

    @Override
    public void processRemittance(String account, LineRechargeRecord record) {
        TransferBank bank = transferBankService.getById(record.getBankId());
        if (Objects.isNull(bank)) {
            lineRechargeRecordService.updateById(record);
            return;
        }
        if (IsEnable.isEnable(bank.getRealAuth())) {
            List<UserBankCard> bankCardList = appUserClient.getUserBankCardList(record.getUserId()).getData();
            String bankAccount = bankCardList.stream().map(UserBankCard::getCardNo).filter(item -> StringUtils.contains(account, item)).findFirst().orElse("");
            if (Func.isNotBlank(bankAccount)) {
                // 校验通过自动上分
                super.processRemittanceAfter(record);
            } else {
                lineRechargeRecordService.updateById(record);
            }
        } else {
            // 非实名认证自动上分
            super.processRemittanceAfter(record);
        }
    }

	private Result processPGP(LineRechargeRecord record, YxBankResponse response, String params, String accNo) {
		if (record.getPayStatus() == 1) {
			return Result.fail("订单已到账");
		}
		if (record.getStatus() == 1) {
			return Result.fail("订单已处理");
		}
		BigDecimal money = new BigDecimal(response.getAmt());
		if (BigDecimal.ZERO.compareTo(money) >= 0) {
			return Result.fail("金额不正确");
		}
		long userId = record.getUserId();
		log.info("用户:{}, 开始处理{}汇款, 虚拟账号:{}, 金额: {}", userId, getType().getValue(), accNo, money);
		String currency = "NTD";
		// 时间为民国 1091224 转 公元 + 1911
		String tDate = response.getTdate();
		Integer date = 19110000 + Integer.parseInt(tDate);
		String account = response.getOacno();
		record.setRemittanceAccount(account);
		record.setRemittanceTime(date.toString().concat(response.getTtime()));
		record.setCurrency(currency);
		record.setPayStatus(1);
		record.setAmount(money);
		record.setCallbackMessage(params);
		// 处理汇款
		processRemittance(account, record);
		return Result.success("處理成功");
	}

	private Result processDiamond(DiamondPurchaseRecord record, YxBankResponse response, String accNo) {
		if (record.getStatus() == 1) {
			return Result.fail("订单已处理");
		}
		BigDecimal money = new BigDecimal(response.getAmt());
		if (BigDecimal.ZERO.compareTo(money) >= 0) {
			return Result.fail("金额不正确");
		}
		long userId = record.getUserId();
		log.info("用户:{}, 开始处理{}汇款, 虚拟账号:{}, 金额: {}", userId, getType().getValue(), accNo, money);
		// 处理汇款
		recordService.updateRecord(record);
		return Result.success("处理成功");
	}
}
