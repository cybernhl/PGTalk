package org.springblade.finance.virtualaccount.handle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springblade.common.constant.RedisLockDefaultConstant;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.tool.utils.Exceptions;
import org.springblade.finance.model.vo.PayResponse;
import org.springblade.finance.service.IDiamondPurchaseRecordService;
import org.springblade.finance.service.LineRechargeRecordService;
import org.springblade.common.utils.NumberUtils;
import org.springblade.finance.virtualaccount.PayConfig;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.enums.BankAccountType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

/**
 * 凯基虚拟账号生成
 *
 * @author Tyd
 * @date 2020/12/22 16:59
 */
@Slf4j
@Service("kjVirtualAccountService")
public class KjVirtualAccountService extends VirtualAccountAbstractService {

    @Autowired
    private LineRechargeRecordService lineRechargeRecordService;

    @Autowired
    private RedisLockClient redisLockClient;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private IDiamondPurchaseRecordService recordService;

    @Override
    public BankAccountType getType() {
        return BankAccountType.KJ;
    }

    public String getOrderNum(String identificationCode) {
        String key = getOrderKey();
        Long value = bladeStringRedis.incr(key);
        if (value == null || value == 0 || value >= 999999) {
            return "";
        }
        return NumberUtils.format(PayConfig.ACCOUNT_CHECK_CODE.length() - identificationCode.length() - PayConfig.EXPIRED_LENGTH, value);
    }

    @Override
    public String getFinalOrderNo(String identificationCode, int payMoney) {
        if (StringUtils.isBlank(identificationCode)) {
            return "";
        }
        String orderNo = getOrderNum(identificationCode);
        DateTime now = DateTime.now();
        String nowStr = now.toString("Y");
        String yearStr = nowStr.substring(nowStr.length() - 1);

        int day = now.getDayOfYear();
        String dayStr = NumberUtils.format(PayConfig.ACCOUNT_CHECK_CODE.length() - identificationCode.length() - orderNo.length() - 1, day);
        String expiredDateStr = yearStr + dayStr;
        orderNo = expiredDateStr + orderNo;
        int checkLength = identificationCode.length() + orderNo.length();
        if (checkLength != PayConfig.ACCOUNT_CHECK_CODE.length()) {
            return null;
        }
        orderNo = identificationCode + orderNo;
        int[] orderNumber = new int[checkLength];
        int[] checkNumber = new int[checkLength];
        for (int i = 0; i < checkLength; i++) {
            orderNumber[i] = Integer.parseInt(String.valueOf(orderNo.charAt(i)));
            checkNumber[i] = Integer.parseInt(String.valueOf(PayConfig.ACCOUNT_CHECK_CODE.charAt(i)));
        }

        int firstTotalNumber = 0;
        for (int i = 0; i < orderNumber.length; i++) {
            int number = orderNumber[i] * checkNumber[i];
            number = number % 10;
            firstTotalNumber = firstTotalNumber + number;
        }
        int firstResult = firstTotalNumber % 10;
        String money = NumberUtils.format(PayConfig.MONEY_CHECK_CODE.length(), payMoney);

        for (int i = 0; i < money.length(); i++) {
            checkNumber[i] = Integer.parseInt(String.valueOf(PayConfig.MONEY_CHECK_CODE.charAt(i)));
        }

        int secondTotalNumber = 0;
        for (int i = 0; i < money.length(); i++) {
            int number = checkNumber[i] * Integer.parseInt(String.valueOf(money.charAt(i)));
            number = number % 10;
            secondTotalNumber = secondTotalNumber + number;
        }
        int secondResult = secondTotalNumber % 10;

        int result = (firstResult + secondResult) % 10;
        result = (10 - result) % 10;
        orderNo = orderNo + result;
        return orderNo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result callback(String params) {
        PayResponse response = JSONObject.parseObject(params, PayResponse.class);
        if (StringUtils.isBlank(response.getACCNO())) {
            return Result.fail("虚拟账号不存在");
        }
        String accNo = response.getACCNO().replaceAll("^(0+)", "");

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
					return processPGP(record,response,params,accNo);
				}
				DiamondPurchaseRecord diamondPurchaseRecord = recordService.getRecordByTransactionId(accNo);
				if (diamondPurchaseRecord != null) {
					return processDiamond(diamondPurchaseRecord,response,accNo);
				}

			}
		} catch (InterruptedException e) {
			throw Exceptions.unchecked(e);
		} finally {
			redisLockClient.unLock(lockName, lockType);
		}
		return Result.fail("处理失败");
    }

    private Result processPGP (LineRechargeRecord record,PayResponse response,String params,String accNo) {
		if (record.getPayStatus() == 1) {
			return Result.fail("订单已到账");
		}
		if (record.getStatus() == 1) {
			return Result.fail("订单已处理");
		}
		if (!StringUtils.equals("+", response.getSIGN())) {
			log.error("异常订单===={}", JSON.toJSONString(response));
			return Result.fail("异常订单");
		}
		BigDecimal money = new BigDecimal(response.getAMT());
		if (BigDecimal.ZERO.compareTo(money) >= 0) {
			return Result.fail("金额不正确");
		}
		long userId = record.getUserId();
		log.info("用户:{}, 开始处理{}汇款, 虚拟账号:{}, 金额: {}", userId, getType().getValue(), accNo, money);
		String currency = response.getCURRENCY();
		String account = response.getRACCNO();
		record.setRemittanceAccount(account);
		record.setRemittanceTime(response.getTDATE().concat(response.getTTIME()));
		record.setCurrency(currency);
		record.setPayStatus(1);
		record.setAmount(money);
		record.setCallbackMessage(params);
		// 处理汇款
		processRemittance(account, record);
		return Result.success("处理成功");
	}

	private Result processDiamond (DiamondPurchaseRecord record,PayResponse response,String accNo) {
		if (record.getStatus() == 1) {
			return Result.fail("订单已到账");
		}
		if (!StringUtils.equals("+", response.getSIGN())) {
			log.error("异常订单===={}", JSON.toJSONString(response));
			return Result.fail("异常订单");
		}
		BigDecimal money = new BigDecimal(response.getAMT());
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
