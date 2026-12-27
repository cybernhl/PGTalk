package org.springblade.creditcard.adapter;

import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.constant.RedisLockDefaultConstant;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.Result;
import org.springblade.core.launch.constant.AppConstant;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.config.CreditCardConfig;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.factory.CreditCardFactory;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardCallbackVO;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.creditcard.service.CreditCardPayService;
import org.springblade.creditcard.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/10/26 15:49
 */
@Slf4j
public abstract class BasicCreditCardAdapter implements CreditCardPayService {

	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;

	@Autowired
	private RedisLockClient redisLockClient;

	@Autowired
	private Environment environment;

	@Autowired
	private CreditCardFactory creditCardFactory;

	@Autowired
	private CreditCardConfig creditCardConfig;

	@Autowired
	private ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;

	protected Boolean isEnableCreditCardPay() {
		String isEnableCreditCardPay = ParamCache.getValue(SysConfigEnum.是否开启信用卡支付.getCode());
		if (StringUtils.isBlank(isEnableCreditCardPay)) {
			return false;
		}
		return Boolean.parseBoolean(isEnableCreditCardPay);
	}

	protected Boolean isEnableCreditCardPayMock() {
		String prod = AppConstant.PROD_CODE;
		List<String> list = new ArrayList<>(Arrays.asList(environment.getActiveProfiles()));
		if (list.contains(prod)) {
			return false;
		}
		return Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启信用卡支付模擬.getCode()), false);
	}

	@Override
	@GlobalTransactional
	public Result callback(String type, Result<CreditCardCallbackVO> callback) {
		CreditCardCallbackVO callbackData = callback.getData();
		String orderNo = callbackData.getOrderNo();
		String lockName = "CreditCardCallbackLock:" + orderNo;
		long waitTime = RedisLockDefaultConstant.WAIT_TIME;
		long leaseTime = RedisLockDefaultConstant.LEASE_TIME;
		TimeUnit timeUnit = RedisLockDefaultConstant.TIMEUNIT;
		LockType lockType = LockType.FAIR;
		try {
			boolean tryLock = redisLockClient.tryLock(lockName, lockType, waitTime, leaseTime, timeUnit);
			if (tryLock) {
				CreditCardConsumerRecord creditCardConsumerRecord = creditCardConsumerRecordService.getCreditCardConsumerRecord(orderNo, type, null);
				if (Func.isEmpty(creditCardConsumerRecord)) {
					return Result.createFail("訂單不存在");
				}
				if (PayStatus.SUCCESS.getCode() == creditCardConsumerRecord.getPayStatus()) {
					log.info("訂單號：{}, {}信用卡已處理成功,查詢結果", orderNo, type);
					return queryOrder(creditCardConsumerRecord);
				}
				if (PayStatus.NO_PAY.getCode() != creditCardConsumerRecord.getPayStatus()) {
					log.error("訂單號：{}, {}信用卡狀態變更======{}", orderNo, type, creditCardConsumerRecord.getPayStatus());
					return Result.fail(503,"訂單正在處理中,請稍後再查看結果");
				}
				if (callback.isSuccess()) {
					if (callbackData.getAmount().compareTo(creditCardConsumerRecord.getAmount()) != 0) {
						creditCardConsumerRecord.setPayStatus(PayStatus.ERROR.getCode());
						creditCardConsumerRecord.setPayStatusDesc("授權金额异常");
						creditCardConsumerRecordService.updateById(creditCardConsumerRecord);
						log.error("訂單號：{}, {}信用卡授權金額異常,訂單金額：{}, 授權金額：{}", orderNo, type, creditCardConsumerRecord.getAmount(), callbackData.getAmount());
						return Result.createFail("授權金额异常");
					}
					creditCardConsumerRecord.setCallbackMessage(callbackData.getCallbackMessage());
					creditCardConsumerRecord.setCardNumber(callbackData.getCardNumber());
					creditCardConsumerRecord.setTransactionId(callbackData.getTransactionId());
					creditCardConsumerRecord.setAuthCode(callbackData.getAuthCode());
					creditCardConsumerRecord.setPayTime(LocalDateTime.parse(callbackData.getPayTime(), DateTimeFormatter.ofPattern(DateUtils.DATE_TIME_PATTERN)));
					log.info("訂單號：{},信用卡校驗通過,開始處理訂單===={}", orderNo, Func.toJson(callbackData));
					return paySuccess(creditCardConsumerRecord);
				}

				int code = callback.getCode();
				if (code == 501 || code == 502) {
					log.error("訂單號：{}, {}信用卡支付失敗==={}", orderNo, type, callback.getMsg());
					creditCardConsumerRecord.setPayStatus(code == 501 ? PayStatus.CANCEL.getCode() : PayStatus.ERROR.getCode());
					creditCardConsumerRecord.setPayStatusDesc(callback.getMsg());
					creditCardConsumerRecord.setUpdateTime(LocalDateTime.now());
					creditCardConsumerRecordService.updateById(creditCardConsumerRecord);
					payFail(orderNo, code, callback.getMsg());
					return Result.fail(callback.getCode(),callback.getMsg());
				}
			}
		} catch (InterruptedException e) {
			log.error("{}信用卡支付回調異常==={}", type, e.getMessage(), e);
			throw new ServiceException("信用卡支付回調異常：" + e.getMessage());
		}
		log.error("訂單號：{}, {}信用卡訂單正在處理中,需刷新查看==={}", orderNo, type, Func.toJson(callbackData));
		return Result.fail(503,"訂單正在處理中,請稍後再查看結果");
	}

	abstract Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord);

	abstract void payFail(String orderNo, Integer code, String msg);

	public abstract Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord);

	/**
	 * 失败后退款
	 * @param creditCardConsumerRecord
	 * @param msg
	 * @return
	 */
	protected Result refundForFailedExecution(CreditCardConsumerRecord creditCardConsumerRecord, String msg) {
		String type = creditCardConfig.getType();
		Integer tradeType = 0;
		if (!isEnableCreditCardPayMock()) {
			Result result = creditCardFactory.getCreditCardService(type).refund(new CreditCardAuthDTO()
					.setTransactionId(creditCardConsumerRecord.getOrderNo())
					.setAmount(creditCardConsumerRecord.getAmount())
					.setApproveCode(creditCardConsumerRecord.getAuthCode())
			);
			if (!result.isSuccess()) {
				return Result.fail(msg);
			}
			if ("03".equals(result.getData().toString())) {
				tradeType = 3;
			}
		}
		LocalDateTime now = LocalDateTime.now();
		creditCardConsumerRecord.setPayStatusDesc(msg);
		creditCardConsumerRecord.setPayStatus(PayStatus.CANCEL.getCode());
		creditCardConsumerRecord.setOrderStatus(2);
		creditCardConsumerRecord.setUpdateTime(now);
		creditCardConsumerRecordService.updateById(creditCardConsumerRecord);

		// 保存授权记录
		CreditCardConsumerDetailRecord creditCardConsumerDetailRecord = new CreditCardConsumerDetailRecord();
		BeanUtil.copy(creditCardConsumerRecord, creditCardConsumerDetailRecord);
		creditCardConsumerDetailRecord.setCreateTime(now);
		creditCardConsumerDetailRecord.setUpdateTime(now);
		creditCardConsumerDetailRecord.setTradeType(tradeType);
		creditCardConsumerDetailRecord.setId(null);
		creditCardConsumerDetailRecord.setAssociateId(creditCardConsumerRecord.getId());
		creditCardConsumerDetailRecordService.save(creditCardConsumerDetailRecord);

		return Result.fail(msg);
	}
}
