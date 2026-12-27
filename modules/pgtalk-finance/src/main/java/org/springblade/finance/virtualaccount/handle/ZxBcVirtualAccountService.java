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
import org.springblade.finance.model.vo.ZxCallbackVO;
import org.springblade.finance.service.IDiamondPurchaseRecordService;
import org.springblade.finance.service.LineRechargeRecordService;
import org.springblade.common.utils.NumberUtils;
import org.springblade.finance.virtualaccount.PayConfig;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.enums.BankAccountType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

/**
 * 中信超商虚拟账号生成
 *
 * @author Tyd
 * @date 2020/12/22 16:59
 */
@Slf4j
@Service("zxBcVirtualAccountService")
public class ZxBcVirtualAccountService extends VirtualAccountAbstractService {

    @Autowired
    private LineRechargeRecordService lineRechargeRecordService;

    @Autowired
	private IDiamondPurchaseRecordService recordService;

    @Autowired
    private RedisLockClient redisLockClient;

	@Autowired
	private BladeStringRedis bladeStringRedis;

    private static final Map<String,Integer> CHARTS_CONVERT = new HashMap<>();

    private static final String[] LETTER1_UPPER = new String[]{"A", "B", "C", "D", "E", "F", "G", "H", "I"};

    private static final String[] LETTER2_UPPER = new String[]{"J", "K", "L", "M", "N", "O", "P", "Q", "R"};

    private static final String[] LETTER3_UPPER = new String[]{"S", "T", "U", "V", "W", "X", "Y", "Z"};

    public static final Integer TWENTY_THOUSAND = 20000;
    public static final Integer FORTY_THOUSAND = 40000;
    public static final Integer SIXTY_THOUSAND = 60000;

    static {
        initCharts(LETTER1_UPPER, 1);
        initCharts(LETTER2_UPPER, 1);
        initCharts(LETTER3_UPPER, 2);
    }

    private static void initCharts(String[] letters, int index) {
        for (int i = 0; i < letters.length; i++) {
            CHARTS_CONVERT.put(letters[i], i + index);
        }
    }

    @Override
    public String getOrderKey() {
        DateTime now = DateTime.now();
        return PayConfig.ORDER_CACHE_KEY + BankAccountType.ZX.name() + ":" + now.toString("YYYY-MM-dd");
    }

    @Override
    public BankAccountType getType() {
        return BankAccountType.ZXBC;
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
        DateTime now = DateTime.now();
        // 第一段
        String firstBarCode = firstBarCode(now, payMoney);
        if (StringUtils.isAnyBlank(firstBarCode)) {
            return "";
        }
        // 第二段
        String secondBarCode = secondBarCode(now, identificationCode, payMoney);
        if (StringUtils.isAnyBlank(secondBarCode)) {
            return "";
        }
        // 第三段
        String thirdBarCode = thirdBarCode(now, payMoney);

        // 檢查碼
        String checkNum = getCheckNum(firstBarCode, secondBarCode, thirdBarCode);

        // 插入檢查碼
        StringBuffer finalThirdBarCode = new StringBuffer(thirdBarCode);
        finalThirdBarCode.insert(4, checkNum);

        StringJoiner result = new StringJoiner(",");
        result.add(firstBarCode);
        result.add(secondBarCode);
        result.add(finalThirdBarCode.toString());
        return result.toString();
    }

    /**
     * 检查码
     * @param firstBarCode
     * @param secondBarCode
     * @param thirdBarCode
     * @return
     */
    private String getCheckNum(String firstBarCode, String secondBarCode, String thirdBarCode) {
        int[] first = transform(firstBarCode);
        int single = 0;
        int dual = 0;
        for (int i = 0; i < first.length; i++) {
            if (((i + 1)&1) == 1) {
                single += first[i];
            } else {
                dual += first[i];
            }
        }

        int[] second = transform(secondBarCode);
        for (int i = 0; i < second.length; i++) {
            if (((i + 1)&1) == 1) {
                single += second[i];
            } else {
                dual += second[i];
            }
        }

        int[] third = transform(thirdBarCode);
        for (int i = 0; i < third.length; i++) {
            if (((i + 1)&1) == 1) {
                single += third[i];
            } else {
                dual += third[i];
            }
        }

        // 計算奇，偶總計 餘 11
        int singleResult = single % 11;
        int dualResult = dual % 11;

        // 處理檢查碼
        String firstCode, secondCode;

        if (singleResult == 0) {
            firstCode = "A";
        } else if (singleResult == 10) {
            firstCode = "B";
        } else {
            firstCode = String.valueOf(singleResult);
        }

        if (dualResult == 0) {
            secondCode = "X";
        } else if (dualResult == 10) {
            secondCode = "Y";
        } else {
            secondCode = String.valueOf(dualResult);
        }
        return firstCode + secondCode;
    }

    /**
     * 转换
     * @param barCode
     * @return
     */
    private int[] transform(String barCode) {
        int length = barCode.length();
        int[] orderNumber = new int[length];
        for (int i = 0; i < length; i++) {
            String temp = String.valueOf(barCode.charAt(i));
            if (CHARTS_CONVERT.containsKey(temp)) {
                orderNumber[i] = CHARTS_CONVERT.get(temp);
            } else {
                orderNumber[i] = Integer.parseInt(temp);
            }
        }
        return orderNumber;
    }

    /**
     * 第一段BarCode
     */
    private String firstBarCode(DateTime now, int payMoney) {
        String nowStr = String.valueOf(Integer.parseInt(now.toString("Y")) - 1911);
        String dateStr = now.toString("MMdd");
        String yearStr = nowStr.substring(nowStr.length() - 2);
        String code = "";
        if (payMoney > SIXTY_THOUSAND) {
            return code;
        }
        if (payMoney <= TWENTY_THOUSAND) {
            code = "X49";
        }
        if (payMoney > TWENTY_THOUSAND && payMoney < FORTY_THOUSAND) {
            code = "X62";
        }
        if (payMoney >= FORTY_THOUSAND && payMoney < SIXTY_THOUSAND) {
            code = "X63";
        }
        return yearStr.concat(dateStr).concat(code);
    }

    /**
     * 第二段BarCode
     */
    private String secondBarCode(DateTime now, String identificationCode, int payMoney) {
        String orderNo = getOrderNum(identificationCode);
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
        String money = NumberUtils.format(PayConfig.ZX_MONEY_CHECK_CODE.length(), payMoney);

        for (int i = 0; i < money.length(); i++) {
            checkNumber[i] = Integer.parseInt(String.valueOf(PayConfig.ZX_MONEY_CHECK_CODE.charAt(i)));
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
        return NumberUtils.format(16, Long.parseLong(orderNo));
    }

    /**
     * 第三段BarCode
     */
    private String thirdBarCode(DateTime now, int payMoney) {
        String dateStr = now.toString("MMdd");
        String money = NumberUtils.format(9, payMoney);
        return dateStr.concat(money);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result callback(String params) {
        ZxCallbackVO response = JSONObject.parseObject(params, ZxCallbackVO.class);
        String body = response.getBody();
        String metaData = body.trim();
        String accountNo = metaData.substring(20, 34).trim();
        String moneyStr = metaData.substring(34, 49).replaceAll("^(0+)", "");
        String tradeDate = metaData.substring(49, 56);
        String tradeTime = metaData.substring(56, 62);
        String sign = metaData.substring(73, 74);
        String identificationCode = metaData.substring(115, 120);
        String fromAccount = metaData.substring(85, 104);
        if (StringUtils.isBlank(accountNo)) {
            return Result.fail("虚拟账号不存在");
        }
        String accNo = identificationCode.concat(accountNo);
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
					return processPGP(record,response,params,accNo, sign, moneyStr,fromAccount,tradeDate,tradeTime);
				}
				DiamondPurchaseRecord diamondPurchaseRecord = recordService.getRecordByTransactionId(accNo);
				if (diamondPurchaseRecord != null) {
					return processDiamond(diamondPurchaseRecord,response,accNo,sign,moneyStr);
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

	private Result processPGP(LineRechargeRecord record, ZxCallbackVO response, String params, String accNo,String sign,String moneyStr,String fromAccount,String tradeDate,String tradeTime) {
		if (record.getPayStatus() == 1) {
			return Result.fail("订单已到账");
		}
		if (record.getStatus() == 1) {
			return Result.fail("订单已处理");
		}
		if (!StringUtils.equals("+", sign)) {
			log.error("异常订单===={}", JSON.toJSONString(response));
			return Result.fail("异常订单");
		}
		BigDecimal money = MoneyFormatUtils.div(new BigDecimal(moneyStr), new BigDecimal("100"), MoneyFormatUtils.DEF_DIV_SCALE);
		if (BigDecimal.ZERO.compareTo(money) >= 0) {
			return Result.fail("金额不正确");
		}
		long userId = record.getUserId();
		log.info("用户:{}, 开始处理{}汇款, 虚拟账号:{}, 金额: {}", userId, getType().getValue(), accNo, money);
		String currency = "NTD";
		record.setRemittanceAccount(fromAccount);
		Integer date = 19110000 + Integer.parseInt(tradeDate);
		record.setRemittanceTime(date.toString().concat(tradeTime));
		record.setCurrency(currency);
		record.setPayStatus(1);
		record.setAmount(money);
		record.setCallbackMessage(params);
		lineRechargeRecordService.updateById(record);
		return Result.success("处理成功");
	}

	private Result processDiamond(DiamondPurchaseRecord record, ZxCallbackVO response, String accNo,String sign,String moneyStr) {
		if (record.getStatus() == 1) {
			return Result.fail("订单已处理");
		}
		if (!StringUtils.equals("+", sign)) {
			log.error("异常订单===={}", JSON.toJSONString(response));
			return Result.fail("异常订单");
		}
		BigDecimal money = MoneyFormatUtils.div(new BigDecimal(moneyStr), new BigDecimal("100"), MoneyFormatUtils.DEF_DIV_SCALE);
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
