package org.springblade.finance.virtualaccount.handle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springblade.common.constant.RedisLockDefaultConstant;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.tool.utils.Exceptions;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.vo.TxBankResponse;
import org.springblade.finance.model.vo.TxResponseVO;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author Tyd
 * @date 2021/03/02 9:09
 */
@Slf4j
@Service("txVirtualAccountService")
public class TxVirtualAccountServiceImpl extends VirtualAccountAbstractService {

    @Autowired
    private LineRechargeRecordService lineRechargeRecordService;

    @Autowired
	private IDiamondPurchaseRecordService diamondPurchaseRecordService;

    @Autowired
    private RedisLockClient redisLockClient;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private TransferBankService transferBankService;

	@Autowired
	private IAppUserClient appUserClient;

    @Override
    public BankAccountType getType() {
        return BankAccountType.TX;
    }

    public String getOrderNum(String identificationCode) {
        String key = getOrderKey();
        Long value = bladeStringRedis.incr(key);
        if (value == null || value == 0 || value >= 999999) {
            return "";
        }
        return NumberUtils.format(PayConfig.TX_ACCOUNT_CHECK_CODE.length() - identificationCode.length() - PayConfig.EXPIRED_LENGTH, value);
    }

    @Override
    public String getFinalOrderNo(String identificationCode, int payMoney) {
        if (StringUtils.isBlank(identificationCode)) {
            return "";
        }
        String orderNo = getOrderNum(identificationCode);
        DateTime now = DateTime.now();
        Integer year = Integer.parseInt(now.toString("Y")) - 1911;
        String yearStr = year.toString().substring(year.toString().length() - 1);
        int day = now.getDayOfYear();
        String dayStr = NumberUtils.format(PayConfig.TX_ACCOUNT_CHECK_CODE.length() - identificationCode.length() - orderNo.length() - 1, day);
        String expiredDateStr = yearStr + dayStr;
        orderNo = orderNo + expiredDateStr;
        int checkLength = identificationCode.length() + orderNo.length();
        if (checkLength != PayConfig.TX_ACCOUNT_CHECK_CODE.length()) {
            return null;
        }
        orderNo = identificationCode + orderNo;
        int[] orderNumber = new int[checkLength];
        int[] checkNumber = new int[checkLength];
        for (int i = 0; i < checkLength; i++) {
            orderNumber[i] = Integer.parseInt(String.valueOf(orderNo.charAt(i)));
            checkNumber[i] = Integer.parseInt(String.valueOf(PayConfig.TX_ACCOUNT_CHECK_CODE.charAt(i)));
        }
        int firstTotalNumber = 0;
        for (int i = 0; i < orderNumber.length; i++) {
            int number = orderNumber[i] * checkNumber[i];
            firstTotalNumber += number;
        }
        String money = NumberUtils.format(PayConfig.TX_MONEY_CHECK_CODE.length(), payMoney);
        for (int i = 0; i < money.length(); i++) {
            checkNumber[i] = Integer.parseInt(String.valueOf(PayConfig.TX_MONEY_CHECK_CODE.charAt(i)));
        }
        int secondTotalNumber = 0;
        for (int i = 0; i < money.length(); i++) {
            int number = checkNumber[i] * Integer.parseInt(String.valueOf(money.charAt(i)));
            secondTotalNumber += number;
        }
        int result = (firstTotalNumber + secondTotalNumber) % 10;
        result = (10 - result) % 10;
        orderNo = orderNo + result;
        return orderNo;
    }

    private TxResponseVO response(String code, String message) {
        TxResponseVO txResponseVO = new TxResponseVO();
        txResponseVO.setStatusCode("200");
        txResponseVO.setResult(code);
        txResponseVO.setMessage(message);
        return txResponseVO;
    }

    @Override
    public TxResponseVO callback(String params) {
        JSONObject jsonObject = JSONObject.parseObject(params);
        JSONObject row = jsonObject.getJSONObject("row");
        TxBankResponse response = JSONObject.parseObject(row.toJSONString(), TxBankResponse.class);
        if (StringUtils.isBlank(response.getTRNACTNO())) {
            return response("0", "虛擬賬號不存在");
        }
        String accNo = response.getTRNACTNO();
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
				DiamondPurchaseRecord diamondPurchaseRecord = diamondPurchaseRecordService.getRecordByTransactionId(accNo);
				if (diamondPurchaseRecord != null) {
					return processDiamond(diamondPurchaseRecord,response,accNo);
				}
				return response("0", "订单不存在");
			}
        } catch (InterruptedException e) {
        	throw Exceptions.unchecked(e);
        } finally {
        	redisLockClient.unLock(lockName, lockType);
        }
		return response("0", "处理失败");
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

	private TxResponseVO processPGP (LineRechargeRecord record, TxBankResponse response, String params, String accNo) {
		if (record.getPayStatus() == 1) {
			return response("0", "订单已到账");
		}
		if (record.getStatus() == 1) {
			return response("0", "订单已处理");
		}
		if (!StringUtils.equals("+", response.getSIGN())) {
			log.error("异常订单===={}", JSON.toJSONString(response));
			return response("0", "异常订单");
		}
		BigDecimal money = new BigDecimal(response.getAMT());
		if (BigDecimal.ZERO.compareTo(money) >= 0) {
			return response("0", "金额不正确");
		}
		long userId = record.getUserId();
		log.info("用户:{}, 开始处理{}汇款, 虚拟账号:{}, 金额: {}", userId, getType().getValue(), accNo, money);
		String account = response.getOUTACTNO();
		record.setRemittanceAccount(account);
		record.setRemittanceTime(response.getSDATE().concat(response.getTIME()));
		record.setCurrency("NTD");
		record.setPayStatus(1);
		record.setAmount(money);
		record.setCallbackMessage(params);
		// 处理汇款
		processRemittance(account, record);
		return response("1", "处理成功");
	}

	private TxResponseVO processDiamond (DiamondPurchaseRecord record, TxBankResponse response, String accNo) {
		if (record.getStatus() == 1) {
			return response("0", "订单已处理");
		}
		if (!StringUtils.equals("+", response.getSIGN())) {
			log.error("异常订单===={}", JSON.toJSONString(response));
			return response("0", "异常订单");
		}
		BigDecimal money = new BigDecimal(response.getAMT());
		if (BigDecimal.ZERO.compareTo(money) >= 0) {
			return response("0", "金额不正确");
		}
		long userId = record.getUserId();
		log.info("用户:{}, 开始处理{}汇款, 虚拟账号:{}, 金额: {}", userId, getType().getValue(), accNo, money);
		// 处理汇款
		diamondPurchaseRecordService.updateRecord(record);
		return response("1", "处理成功");
	}
}
