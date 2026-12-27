package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.LineRechargeVO;
import org.springblade.im.activity.enums.RechargeMode;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.third.cache.ThirdManagerCache;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.entity.ThirdRechargeCodeRecord;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.third.enums.RechargeState;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.system.cache.ParamCache;
import org.springblade.third.cache.RechargeCodeManager;
import org.springblade.third.model.dto.PgRechargeOrderDTO;
import org.springblade.third.model.vo.PaymentCodeInfo;
import org.springblade.third.model.vo.RechargeOrderVO;
import org.springblade.third.sender.FanoutSender;
import org.springblade.third.service.IThirdRechargeCodeRecordService;
import org.springblade.third.service.RechargePayService;
import org.springblade.third.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 付款碼支付
 *
 * @author Tyd
 * @date 2022-10-13 18:27
 */
@Service
public class RechargePayServiceImpl implements RechargePayService {

	@Autowired
	private IFinanceClient financeClient;

	@Autowired
	private RechargeCodeManager rechargeCodeManager;

	@Autowired
	private IThirdRechargeCodeRecordService thirdRechargeCodeRecordService;

	@Autowired
	private MessageFactory msgFactory;

	@Autowired
	private ProducerManger producerManger;

	@Autowired
	private FanoutSender fanoutSender;

	@Override
	public Result<PaymentCodeInfo> generateRechargeCode(Long userId, BigDecimal amount) {
		if (!Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否開啟儲值碼.getCode()), true)) {
			return Result.getResponse(2, TipConstant.NOT_OPEN);
		}
		int rechargeLimit = Func.toInt(ParamCache.getValue(SysConfigEnum.用戶每天儲值上限.getCode()), 20000);
		Date now = DateUtils.now();
		Date startTime = DateUtils.getStartTime(now);
		Date endTime = DateUtils.getEndTime(now);
		BigDecimal sumRechargePgTotal = thirdRechargeCodeRecordService.sumRechargePgTotalLimit(userId, startTime.getTime(), endTime.getTime());
		if (sumRechargePgTotal.add(amount).compareTo(new BigDecimal(rechargeLimit + "")) > 0) {
			return Result.getResponse(3, TipConstant.NOT_OPEN, rechargeLimit);
		}
		String userPaymentCode = IdWorker.getIdStr();
		int expirationTime = Func.toInt(ParamCache.getValue(SysConfigEnum.儲值碼過期時間.getCode()), 30);
		Long userPaymentCodeExpired = TimeUnit.MINUTES.toSeconds(expirationTime);
		rechargeCodeManager.saveUserRechargeCode(userId, userPaymentCode, userPaymentCodeExpired);
		rechargeCodeManager.saveUserRechargeAmount(userPaymentCode, amount, userPaymentCodeExpired);
		return Result.data(new PaymentCodeInfo(userPaymentCode, 0, userPaymentCodeExpired));
	}

	@Override
	@RedisLock(value = "RechargeOrderLock:", param = "#pgRechargeOrderDTO.outTradeNo")
	public ApiResult<RechargeOrderVO> generateRechargeOrder(PgRechargeOrderDTO pgRechargeOrderDTO) {

		String mchId = pgRechargeOrderDTO.getMchId();
		String outTradeNo = pgRechargeOrderDTO.getOutTradeNo();
		String rechargeCode = pgRechargeOrderDTO.getRechargeCode();
		if (StringUtils.isAnyBlank(mchId, outTradeNo, rechargeCode)) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}

		if (!Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否開啟儲值碼.getCode()), true)) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}

		BigDecimal amount = rechargeCodeManager.getUserRechargeAmount(rechargeCode);
		if (Func.isEmpty(amount) || BigDecimal.ZERO.compareTo(amount) >= 0) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}

		Long rechargeUser = rechargeCodeManager.getRechargeUser(rechargeCode);
		if (Func.isEmpty(rechargeUser) || rechargeUser == 0) {
			return ApiResult.fail(PayStatusCodeEnum.BUYER_MISMATCH);
		}

		BigDecimal rechargeLimit = new BigDecimal(Func.toStr(ParamCache.getValue(SysConfigEnum.用戶每天儲值上限.getCode()), "20000"));
		Date now = DateUtils.now();
		Date startTime = DateUtils.getStartTime(now);
		Date endTime = DateUtils.getEndTime(now);
		BigDecimal sumRechargePgTotal = thirdRechargeCodeRecordService.sumRechargePgTotalLimit(rechargeUser, startTime.getTime(), endTime.getTime());
		if (sumRechargePgTotal.add(amount).compareTo(rechargeLimit) > 0) {
			return ApiResult.fail(PayStatusCodeEnum.USER_RECHARGE_LIMIT);
		}

		MerchantManager merchantManager = ThirdManagerCache.getMerchantManager(mchId);
		if (Func.isEmpty(merchantManager)) {
			return ApiResult.fail(PayStatusCodeEnum.MCH_NOT_EXISTS);
		}

		ThirdRechargeCodeRecord existThirdRechargeCodeRecord = thirdRechargeCodeRecordService.getThirdRechargeCodeRecord(outTradeNo, mchId);
		if (Func.isNotEmpty(existThirdRechargeCodeRecord)) {
			return ApiResult.fail(PayStatusCodeEnum.OUT_TRADE_NO_USED);
		}

		if (thirdRechargeCodeRecordService.existRechargeOrderByRechargeCode(rechargeCode, mchId)) {
			return ApiResult.fail(PayStatusCodeEnum.AUTH_CODE_ERROR);
		}

		String orderNo = IdWorker.getIdStr();

		ThirdRechargeCodeRecord thirdRechargeCodeRecord = new ThirdRechargeCodeRecord();
		thirdRechargeCodeRecord.setId(orderNo);
		thirdRechargeCodeRecord.setMchName(merchantManager.getName());
		thirdRechargeCodeRecord.setUserId(rechargeUser);
		thirdRechargeCodeRecord.setBusinessId(merchantManager.getUserId());
		thirdRechargeCodeRecord.setMchId(mchId);
		thirdRechargeCodeRecord.setOutTradeNo(outTradeNo);
		thirdRechargeCodeRecord.setAmount(amount);
		thirdRechargeCodeRecord.setTradeState(RechargeState.PENDING.name());
		thirdRechargeCodeRecord.setTradeStateDesc(RechargeState.PENDING.getMessage());
		thirdRechargeCodeRecord.setAttach(pgRechargeOrderDTO.getAttach());
		thirdRechargeCodeRecord.setRechargeCode(rechargeCode);
		LocalDateTime createTime = LocalDateTime.now();
		thirdRechargeCodeRecord.setCreateTime(createTime);
		thirdRechargeCodeRecord.setUpdateTime(createTime);
		thirdRechargeCodeRecordService.save(thirdRechargeCodeRecord);

		return ApiResult.data(BeanUtil.copy(thirdRechargeCodeRecord, RechargeOrderVO.class));
	}

	@Override
	@RedisLock(value = "RechargeOrderLock:", param = "#pgRechargeOrderDTO.outTradeNo")
	public ApiResult<RechargeOrderVO> confirmRecharge(PgRechargeOrderDTO pgRechargeOrderDTO) {
		String mchId = pgRechargeOrderDTO.getMchId();
		String outTradeNo = pgRechargeOrderDTO.getOutTradeNo();
		ThirdRechargeCodeRecord thirdRechargeCodeRecord = thirdRechargeCodeRecordService.getThirdRechargeCodeRecord(outTradeNo, mchId);
		if (Func.isEmpty(thirdRechargeCodeRecord)) {
			return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_EXIST);
		}
		if (!RechargeState.PENDING.name().equals(thirdRechargeCodeRecord.getTradeState())) {
			return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_EXIST);
		}
		Long userId = thirdRechargeCodeRecord.getUserId();
		Long businessId = thirdRechargeCodeRecord.getBusinessId();
		BigDecimal amount = thirdRechargeCodeRecord.getAmount();

		BigDecimal userBalance = financeClient.getBalance(thirdRechargeCodeRecord.getUserId()).getData();
		thirdRechargeCodeRecord.setInitBalance(userBalance);
		thirdRechargeCodeRecord.setCurrentBalance(userBalance.add(amount));
		thirdRechargeCodeRecord.setTradeState(RechargeState.SUCCESS.name());
		thirdRechargeCodeRecord.setTradeStateDesc(RechargeState.SUCCESS.getMessage());
		LocalDateTime now = LocalDateTime.now();
		thirdRechargeCodeRecord.setUpdateTime(now);
		thirdRechargeCodeRecord.setRechargeTime(now);
		thirdRechargeCodeRecordService.updateById(thirdRechargeCodeRecord);

		R<Long> singleTransaction = financeClient.singleTransaction(userId, businessId, amount, "線下儲值", thirdRechargeCodeRecord.getId(), 1, WalletAccountEnum.普通账户.getCode(), MoneyTypeEnum.線下儲值.getCode());
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage successMsg = msgFactory.rechargeSuccessNotice(user, businessId, thirdRechargeCodeRecord.getMchName(), amount, now);
		producerManger.sendForwardAndStoreMsg(successMsg, userId);

		fanoutSender.sendLinePresentationMsg(new LineRechargeVO()
			.setUserId(userId).setOrderNo(thirdRechargeCodeRecord.getId()).setAmount(amount).setRechargeMode(RechargeMode.OFFLINE.getCode())
		);

		rechargeCodeManager.delUserRechargeCode(userId, thirdRechargeCodeRecord.getRechargeCode());

		RechargeOrderVO rechargeOrderVO = BeanUtil.copy(thirdRechargeCodeRecord, RechargeOrderVO.class);
		rechargeOrderVO.setTransactionId(thirdRechargeCodeRecord.getId());
		rechargeOrderVO.setRechargeTime(DateUtils.formatDateTime(thirdRechargeCodeRecord.getRechargeTime()));
		return ApiResult.data(rechargeOrderVO);
	}

	@Override
	@RedisLock(value = "RechargeOrderLock:", param = "#pgRechargeOrderDTO.outTradeNo")
	public ApiResult<RechargeOrderVO> cancelRecharge(PgRechargeOrderDTO pgRechargeOrderDTO) {
		String mchId = pgRechargeOrderDTO.getMchId();
		String outTradeNo = pgRechargeOrderDTO.getOutTradeNo();
		ThirdRechargeCodeRecord thirdRechargeCodeRecord = thirdRechargeCodeRecordService.getThirdRechargeCodeRecord(outTradeNo, mchId);
		if (Func.isEmpty(thirdRechargeCodeRecord)) {
			return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_EXIST);
		}
		if (!RechargeState.PENDING.name().equals(thirdRechargeCodeRecord.getTradeState())) {
			return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_EXIST);
		}
		thirdRechargeCodeRecord.setTradeState(RechargeState.CANCEL.name());
		thirdRechargeCodeRecord.setTradeStateDesc(RechargeState.CANCEL.getMessage());
		thirdRechargeCodeRecord.setUpdateTime(LocalDateTime.now());
		boolean update = thirdRechargeCodeRecordService.updateById(thirdRechargeCodeRecord);
		if (update) {
			Long userId = thirdRechargeCodeRecord.getUserId();
			rechargeCodeManager.delUserRechargeCode(userId, thirdRechargeCodeRecord.getRechargeCode());
			ImUser user = PGTalkUserCache.getImUser(userId);
			ImMessage refresh = msgFactory.refreshQrCodeNotice(user, "RechargeCode");
			producerManger.sendForwardAndStoreMsg(refresh, userId);
		}
		return ApiResult.data(BeanUtil.copy(thirdRechargeCodeRecord, RechargeOrderVO.class));
	}

	@Override
	public ApiResult<RechargeOrderVO> queryRechargeRecord(PgRechargeOrderDTO pgRechargeOrderDTO) {
		String mchId = pgRechargeOrderDTO.getMchId();
		String outTradeNo = pgRechargeOrderDTO.getOutTradeNo();
		ThirdRechargeCodeRecord thirdRechargeCodeRecord = thirdRechargeCodeRecordService.getThirdRechargeCodeRecord(outTradeNo, mchId);
		if (Func.isEmpty(thirdRechargeCodeRecord)) {
			return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_EXIST);
		}
		BigDecimal balance = financeClient.getBalance(thirdRechargeCodeRecord.getBusinessId(), WalletAccountEnum.商家账户).getData();
		RechargeOrderVO rechargeOrderVO = BeanUtil.copy(thirdRechargeCodeRecord, RechargeOrderVO.class);
		rechargeOrderVO.setTransactionId(thirdRechargeCodeRecord.getId());
		if (Func.isNotEmpty(thirdRechargeCodeRecord.getRechargeTime())) {
			rechargeOrderVO.setRechargeTime(DateUtils.formatDateTime(thirdRechargeCodeRecord.getRechargeTime()));
		}
		return ApiResult.data(rechargeOrderVO);
	}
}
