package org.springblade.creditcard.adapter;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.dtp.core.thread.DtpExecutor;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.OrderType;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.config.CreditCardConfig;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.factory.CreditCardFactory;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardPayDTO;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.creditcard.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.enums.PayModelEnums;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.movie.entity.MovieBuyRecords;
import org.springblade.im.movie.entity.MovieSet;
import org.springblade.im.movie.feign.IMovieClient;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 购买钻石信用卡适配器
 *
 * @author Tyd
 * @date 2021/08/16 15:45
 */
@Slf4j
@Service
public class MovieCreditCardAdapter extends BasicCreditCardAdapter {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private IMovieClient movieClient;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;
	@Autowired
	private CreditCardFactory creditCardFactory;
	@Autowired
	private CreditCardConfig creditCardConfig;
	@Autowired
	private ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;
	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Override
	public OrderType getOrderType() {
		return OrderType.Movie;
	}

	@Override
	@GlobalTransactional
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		R<MovieSet> data = movieClient.getMovieSet(creditCardPayDTO.getProductId());
		if (!data.isSuccess()) {
			return Result.createFail(TipConstant.PRODUCT_NOT_EXIT);
		}
		MovieSet movieSet = data.getData();
		if (movieSet == null) {
			return Result.createFail(TipConstant.PRODUCT_NOT_EXIT);
		}
		R<UserCreditCard> getCreditCard = appUserClient.getCreditCard(loginUserId, creditCardPayDTO.getCreditCardId());
		if (!getCreditCard.isSuccess()) {
			return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
		}
		R<String> checkRecords = movieClient.checkRecords(loginUserId, creditCardPayDTO.getProductId());
		if (!checkRecords.isSuccess()) {
			return Result.createFail(TipConstant.ERROR);
		}
		UserCreditCard creditCard = getCreditCard.getData();
		String remark = "購買影片";
		String transactionId = IdWorker.getIdStr();
		String orderNo = IdWorker.getIdStr();
		int orderType = getOrderType().getCode();
		BigDecimal price = movieSet.getMovieSetPrice();
		String type = creditCardConfig.getType();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(loginUserId, creditCardPayDTO.getBusinessId(), movieSet.getMovieSetPrice(), creditCardPayDTO.getUsePt(), getOrderType().getCode(), creditCardPayDTO.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(TipConstant.ERROR);
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		CreditCardAuthDTO creditCardAuthDTO = new CreditCardAuthDTO()
			.setTransactionId(transactionId)
			.setOrderType(orderType)
			.setAmount(price)
			.setRemark(remark)
			.setAppType(creditCardPayDTO.getAppType())
			.setCardNo(creditCard.getCardNo())
			.setExpireDate(creditCard.getYear() + creditCard.getMonth())
			.setSecurityCode(creditCard.getSecurityCode());
		Result result;
		if (!isEnableCreditCardPayMock()) {
			result = creditCardFactory.getCreditCardService(type).creditCardAuth(creditCardAuthDTO);
		} else {
			result = creditCardFactory.getCreditCardService(type).creditCardAuthMock(creditCardAuthDTO);
		}
		if (result.isSuccess()) {
			Long records = buildMovieBuyRecords(loginUserId, movieSet,  PayStatus.NO_PAY.getCode(), transactionId,orderNo, PayModelEnums.信用卡.getValue(),creditCardPayDTO.getBusinessId());
			creditCardConsumerRecordService.saveCreditCardConsumerRecord(transactionId, orderNo, loginUserId, 0L, type, movieSet.getMovieSetPrice(), orderType, remark, Func.toJson(discountActivityPayBO));
		}
		return result;
	}

	public Long buildMovieBuyRecords(Long loginUserId, MovieSet movieSet,Integer status, String transactionId,String orderNo, Integer payModel,Long businessId) {
		MovieBuyRecords record = new MovieBuyRecords();
		record.setTransactionId(transactionId);
		record.setOrderNo(orderNo);
		record.setUserId(loginUserId);
		record.setCreateTime(LocalDateTime.now());
		record.setUpdateTime(LocalDateTime.now());
		record.setPayType(payModel);
		record.setPayMoney(movieSet.getMovieSetPrice());
		record.setMovieSetId(movieSet.getId());
		record.setMovieId(movieSet.getMovieId());
		record.setEpisodeNumber(movieSet.getEpisodeNumber());
		record.setStatus(status);
		record.setBusinessId(businessId);
		R<Long> saveMovieBuyRecords = movieClient.saveMovieBuyRecords(record);
		boolean success =  saveMovieBuyRecords.isSuccess();
		if (success) {
			return saveMovieBuyRecords.getData();
		}
		return null;
	}

	@Override
	Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<MovieBuyRecords> data = movieClient.getRecordsByOrderNo(creditCardConsumerRecord.getAssociateId());
		if (!data.isSuccess()) {
			return Result.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		MovieBuyRecords record = data.getData();
		if (record == null) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (record.getStatus() == 1) {
			return Result.createFail(TipConstant.ORDER_HAS_ARRIVED);
		}
		if (record.getStatus() != 0) {
			return Result.createFail(TipConstant.ORDER_PAYMENT_FAILED);
		}
		R<MovieBuyRecords> movieCreditCardPaySuccess = movieClient.movieCreditCardPaySuccess(creditCardConsumerRecord.getUserId(), creditCardConsumerRecord.getAssociateId(), creditCardConsumerRecord.getExtendData());
		if (!movieCreditCardPaySuccess.isSuccess()) {
			throw new ServiceException(movieCreditCardPaySuccess.getMsg());
		}
		record = movieCreditCardPaySuccess.getData();
		LocalDateTime now = LocalDateTime.now();
		creditCardConsumerRecord.setPayStatus(PayStatus.SUCCESS.getCode());
		creditCardConsumerRecord.setUpdateTime(now);
		creditCardConsumerRecordService.updateById(creditCardConsumerRecord);
		// 保存授权记录
		CreditCardConsumerDetailRecord creditCardConsumerDetailRecord = new CreditCardConsumerDetailRecord();
		BeanUtil.copy(creditCardConsumerRecord, creditCardConsumerDetailRecord);
		creditCardConsumerDetailRecord.setCreateTime(now);
		creditCardConsumerDetailRecord.setUpdateTime(now);
		creditCardConsumerDetailRecord.setTradeType(1);
		creditCardConsumerDetailRecord.setAssociateId(creditCardConsumerRecord.getId());
		creditCardConsumerDetailRecordService.save(creditCardConsumerDetailRecord);
		MovieBuyRecords finalRecord = record;
		asyncTaskExecutor.execute(() -> financeClient.createInvoice(finalRecord.getUserId(), finalRecord.getId().toString(), this.getOrderType().getCode(), finalRecord.getPayMoney()));
		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("payment", record.getPaymentAmountTotal());
		resultMap.put("discountMoney", MoneyFormatUtils.toString(record.getDiscount()));
		resultMap.put("couponDiscountMoney",MoneyFormatUtils.toString(record.getCouponDiscountMoney()));
		resultMap.put("ptDiscountMoney", MoneyFormatUtils.toString(record.getPtDiscountMoney()));
		resultMap.put("realMoney", MoneyFormatUtils.toString(record.getPayMoney()));
		resultMap.put("orderNo", record.getTransactionId());
		resultMap.put("payTime", DateUtils.formatDateTime(record.getCreateTime()));
		return Result.data(resultMap);
	}

	@Override
	void payFail(String orderNo, Integer code, String msg) {
		movieClient.updateMovieBuyRecordStatus(orderNo, code);
	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<MovieBuyRecords> data = movieClient.getRecordsByOrderNo(creditCardConsumerRecord.getAssociateId());
		if (!data.isSuccess()) {
			return Result.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		MovieBuyRecords record = data.getData();
		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("payment", record.getPaymentAmountTotal());
		resultMap.put("discountMoney", MoneyFormatUtils.toString(record.getDiscount()));
		resultMap.put("couponDiscountMoney",MoneyFormatUtils.toString(record.getCouponDiscountMoney()));
		resultMap.put("ptDiscountMoney", MoneyFormatUtils.toString(record.getPtDiscountMoney()));
		resultMap.put("realMoney", MoneyFormatUtils.toString(record.getPayMoney()));
		resultMap.put("orderNo", record.getTransactionId());
		resultMap.put("payTime", DateUtils.formatDateTime(record.getCreateTime()));
		return Result.data(resultMap);
	}


}
