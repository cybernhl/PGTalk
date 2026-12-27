package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.common.utils.ResultCode;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.http.ResponseSpec;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.DiscountTransactionDTO;
import org.springblade.im.finance.dto.PayAnalyzeDataDTO;
import org.springblade.im.finance.dto.PayOrderDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.vo.PgPayOrderVO;
import org.springblade.im.mapper.UserPayOrdersMapper;
import org.springblade.im.third.cache.ThirdManagerCache;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.third.enums.TradeState;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springblade.third.cache.PaymentCodeManager;
import org.springblade.third.model.dto.PgPayOrderDTO;
import org.springblade.third.model.dto.PgPayQueryOrderDTO;
import org.springblade.third.model.enums.AppType;
import org.springblade.third.model.enums.CallbackStatus;
import org.springblade.third.model.vo.PayCallbackVO;
import org.springblade.third.model.vo.PayOrderCallbackVO;
import org.springblade.third.service.MerchantManagerService;
import org.springblade.third.service.MicroPayService;
import org.springblade.third.service.UserPayOrdersService;
import org.springblade.third.utils.ApiUtils;
import org.springblade.third.utils.MessageFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 用户支付订单表 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
@Slf4j
@Service
public class UserPayOrdersServiceImpl extends ServiceImpl<UserPayOrdersMapper, UserPayOrders> implements UserPayOrdersService {

    @Autowired
    private MerchantManagerService merchantManagerService;
    @Autowired
    private IAppUserClient appUserClient;
    @Autowired
    private IFinanceClient financeClient;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
    @Autowired
    private RetryTemplate retryTemplate;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private MicroPayService microPayService;
	@Autowired
	private PaymentCodeManager paymentCodeManager;

    @Override
    public UserPayOrders getPayOrderByOutTradeNo(String outTradeNo, String mchId) {
        return this.lambdaQuery().eq(UserPayOrders::getOutTradeNo, outTradeNo).eq(Func.isNotBlank(mchId), UserPayOrders::getMchId, mchId).one();
    }

    @Override
    public UserPayOrders getPayOrderByTransactionId(String transactionId, String mchId) {
        return this.lambdaQuery().eq(UserPayOrders::getTransactionId, transactionId).eq(UserPayOrders::getMchId, mchId).one();
    }

	public boolean existPayOrderByPaymentCode(String paymentCode, String mchId) {
		return this.lambdaQuery().eq(UserPayOrders::getPaymentCode, paymentCode).eq(UserPayOrders::getMchId, mchId).last("Limit 1").count() > 0;
	}

    @Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "PGPayBuildOrder:", param = "#payOrderDTO.outTradeNo")
	public ApiResult buildOrder(PgPayOrderDTO payOrderDTO) {
		if (StringUtils.isAnyBlank(payOrderDTO.getMchId(), payOrderDTO.getDescription(), payOrderDTO.getExpireTime(), payOrderDTO.getOutTradeNo())) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}

		if (Func.isNull(payOrderDTO.getAmount()) || Func.isNull(payOrderDTO.getPayFee()) || Func.isNull(payOrderDTO.getTotal())) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}

		if (BigDecimal.ZERO.compareTo(payOrderDTO.getAmount()) >= 0 || BigDecimal.ZERO.compareTo(payOrderDTO.getPayFee()) > 0 || BigDecimal.ZERO.compareTo(payOrderDTO.getTotal()) >= 0) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}
		BigDecimal useDiscountMoney = payOrderDTO.getUseDiscountMoney();
		if (Func.isEmpty(useDiscountMoney)) {
			useDiscountMoney = payOrderDTO.getTotal();
		}

		Long paymentUser = 0L;
		if (StringUtils.equalsIgnoreCase(AppType.MICROPAY.getValue(), payOrderDTO.getTradeType())) {
			if (Func.isBlank(payOrderDTO.getPaymentCode())) {
				return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
			}

			if (useDiscountMoney.compareTo(payOrderDTO.getTotal()) > 0) {
				return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
			}

			paymentUser = paymentCodeManager.getPaymentUser(payOrderDTO.getPaymentCode());
			if (Func.isEmpty(paymentUser) || paymentUser == 0) {
				return ApiResult.fail(PayStatusCodeEnum.BUYER_MISMATCH);
			}

			if (existPayOrderByPaymentCode(payOrderDTO.getPaymentCode(), payOrderDTO.getMchId())) {
				return ApiResult.fail(PayStatusCodeEnum.AUTH_CODE_ERROR);
			}
		}

		MerchantManager merchantManager = merchantManagerService.getMerchantInfoByMchId(payOrderDTO.getMchId());
		if (Objects.isNull(merchantManager)) {
			return ApiResult.fail(PayStatusCodeEnum.MCH_NOT_EXISTS);
		}

		UserPayOrders userPayOrders = getPayOrderByOutTradeNo(payOrderDTO.getOutTradeNo(), payOrderDTO.getMchId());

		if (Objects.nonNull(userPayOrders)) {
			return ApiResult.fail(PayStatusCodeEnum.OUT_TRADE_NO_USED);
		}

		String orderNo = IdWorker.getIdStr();

		UserPayOrders payOrders = new UserPayOrders();
		payOrders.setId(orderNo);
		payOrders.setAmount(payOrderDTO.getAmount());
		payOrders.setPayFee(payOrderDTO.getPayFee());
		payOrders.setTotal(payOrderDTO.getTotal());
		payOrders.setTradeState(TradeState.NOT_PAY.name());
		payOrders.setTradeStateDesc(TradeState.NOT_PAY.getMessage());
		payOrders.setMchId(payOrderDTO.getMchId());
		payOrders.setTradeType(payOrderDTO.getTradeType());
		payOrders.setBusinessId(merchantManager.getUserId());
		payOrders.setOutTradeNo(payOrderDTO.getOutTradeNo());
		payOrders.setDescription(payOrderDTO.getDescription());
		payOrders.setNotifyUrl(payOrderDTO.getNotifyUrl());
		payOrders.setRedirectUrl(payOrderDTO.getRedirectUrl());
		payOrders.setAttach(payOrderDTO.getAttach());
		payOrders.setExpireTime(LocalDateTime.parse(payOrderDTO.getExpireTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		if (StringUtils.equalsIgnoreCase(AppType.MICROPAY.getValue(), payOrderDTO.getTradeType())) {
			payOrders.setUserId(paymentUser);
			payOrders.setPaymentCode(payOrderDTO.getPaymentCode());
		}
		payOrders.setUseDiscountMoney(useDiscountMoney);
		payOrders.setCallback(CallbackStatus.CALLBACK_WAIT.getCode());
		LocalDateTime now = LocalDateTime.now();
		payOrders.setCreateTime(now);
		payOrders.setUpdateTime(now);
		save(payOrders);

		return processingReturnApiResult(payOrders, merchantManager);
    }

    /**
     * 处理返回结果
     * @param payOrders
     * @param merchantManager
     * @return
     */
    public ApiResult processingReturnApiResult(UserPayOrders payOrders, MerchantManager merchantManager) {
		String tradeType = payOrders.getTradeType();
		String orderNo = payOrders.getId();
		String mchId = payOrders.getMchId();
		String dataKey = merchantManager.getDataKey();
		boolean isAesNew = merchantManager.getAesNew() == 1;
		AppType appType = AppType.acquireByCode(tradeType);
		switch (appType) {
			case WEB:
                String sysConfig = ParamCache.getValue(SysConfigEnum.PG支付中间页地址.getCode());
                String encode = ApiUtils.encodeData(dataKey, orderNo, isAesNew);
                try {
                    encode = URLEncoder.encode(encode, "UTF-8");
                } catch (UnsupportedEncodingException e) {
                    log.error("支付中間頁,Encode失敗", e);
                }
                String pageUrl = sysConfig.replace("APPID", mchId).replace("PREPAYID", encode);
                return ApiResult.data(pageUrl);
			case QRCODE:
                String qrCodeUrlConfig = ParamCache.getValue(SysConfigEnum.PG支付二维码.getCode());
                String qrCodeEncode = ApiUtils.encodeData(dataKey, orderNo, isAesNew);
                try {
                    qrCodeEncode = URLEncoder.encode(qrCodeEncode, "UTF-8");
                } catch (UnsupportedEncodingException e) {
                    log.error("二维码支付,Encode失敗", e);
                }
                String qrCodeUrl = qrCodeUrlConfig.replace("APPID", mchId).replace("PREPAYID", qrCodeEncode);
                return ApiResult.data(qrCodeUrl);
			case MICROPAY:
				return microPayService.microPay(payOrders, merchantManager);
            default:
                return ApiResult.data(orderNo);
        }
    }


    @Override
    public Result analyzeData(PayAnalyzeDataDTO dto) {

        MerchantManager merchantManager = merchantManagerService.getMerchantInfoByMchId(dto.getMchId());
        if (Objects.isNull(merchantManager)) {
            return Result.createFail(TipConstant.BUSINESS_NOT_EXISTS);
        }

        String dataKey = merchantManager.getDataKey();

        String data = dto.getData();
		if (Func.isBlank(data)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}

        try {
			data = data.replace(" ", "+");
            // 處理base64轉義字符
            if (!StringUtils.contains(data, "+")) {
                data = URLDecoder.decode(data, "UTF-8");
            }
        } catch (UnsupportedEncodingException e) {
            log.error("decode失敗", e);
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
        }

        String decodeData = ApiUtils.decodeData(dataKey, data, merchantManager.getAesNew() == 1);

        UserPayOrders userPayOrders = this.getById(decodeData);

        if (Objects.isNull(userPayOrders)) {
            return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
        }

		if (TradeState.CLOSED.name().equals(userPayOrders.getTradeState())) {
			return Result.createFail(TipConstant.ORDER_CLOSED);
		}

        if (!TradeState.NOT_PAY.name().equals(userPayOrders.getTradeState())) {
            return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
        }

		PgPayOrderVO orderVO = new PgPayOrderVO();
        orderVO.setOutTradeNo(userPayOrders.getOutTradeNo());
        orderVO.setName(merchantManager.getName());
        orderVO.setDescription(userPayOrders.getDescription());
        orderVO.setTotal(MoneyFormatUtils.toString(userPayOrders.getTotal()));
        orderVO.setBusinessId(userPayOrders.getBusinessId());
        orderVO.setTradeType(userPayOrders.getTradeType());
        orderVO.setRedirectUrl(userPayOrders.getRedirectUrl());
        orderVO.setAppId(dto.getMchId());

        Map<String, Object> map = Maps.newHashMap();
        map.put("order", orderVO);
        return Result.createSuccessData(map);
    }

	@Override
	@GlobalTransactional
	public Result payOrder(PayOrderDTO dto) {
		Long userId = dto.getUserId();
		String outTradeNo = dto.getOutTradeNo();
		String payPwd = dto.getPayPwd();
		String mchId = dto.getMchId();
		if (StringUtils.isBlank(payPwd)) {
			return Result.createFail(TipConstant.PAY_PWD_INCORRECT);
		}
		R validatePayPwd = appUserClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		UserPayOrders userPayOrders = getPayOrderByOutTradeNo(outTradeNo, mchId);
		if (Objects.isNull(userPayOrders)) {
			return Result.getResponse(PayStatusCodeEnum.ORDER_NOT_EXIST.getCode(), TipConstant.ORDER_DOES_NOT_EXIST, outTradeNo);
		}
		if (TradeState.CLOSED.name().equals(userPayOrders.getTradeState())) {
			return Result.getResponse(PayStatusCodeEnum.ORDER_CLOSED.getCode(), TipConstant.ORDER_CLOSED, outTradeNo);
		}
		if (!(TradeState.NOT_PAY.name().equals(userPayOrders.getTradeState()) || TradeState.USER_PAYING.name().equals(userPayOrders.getTradeState()))) {
			return Result.getResponse(PayStatusCodeEnum.ORDER_NOT_EXIST.getCode(), TipConstant.ORDER_DOES_NOT_EXIST, outTradeNo);
		}
		MerchantManager merchantManager = ThirdManagerCache.getMerchantManager(userPayOrders.getMchId());
		if (Func.isEmpty(merchantManager)) {
			return Result.getResponse(PayStatusCodeEnum.MCH_NOT_EXISTS.getCode(), TipConstant.BUSINESS_NOT_EXISTS, outTradeNo);
		}
		LocalDateTime now = LocalDateTime.now();
		if (Func.isNotEmpty(userPayOrders.getExpireTime()) && now.isAfter(userPayOrders.getExpireTime())) {
			userPayOrders.setTradeState(TradeState.PAY_ERROR.name());
			userPayOrders.setTradeStateDesc("订单已过期");
			updateById(userPayOrders);
			if (StringUtils.equalsIgnoreCase(AppType.MICROPAY.getValue(), userPayOrders.getTradeType())) {
				paymentCodeManager.delUserPaymentCode(userId, userPayOrders.getPaymentCode());
			}
			// 回调
			processCallback(PayStatusCodeEnum.ORDER_EXPIRED.getCode(), PayStatusCodeEnum.ORDER_EXPIRED.getMessage(), userPayOrders, merchantManager);
			return Result.getResponse(PayStatusCodeEnum.ORDER_EXPIRED.getCode(), TipConstant.ORDER_HAS_EXPIRED, outTradeNo);
		}
		BigDecimal paymentAmount;
		if (StringUtils.equalsIgnoreCase(AppType.MICROPAY.getValue(), userPayOrders.getTradeType())) {
			paymentAmount = userPayOrders.getUseDiscountMoney();
		} else {
			paymentAmount = userPayOrders.getTotal();
		}
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(userId, merchantManager.getUserId(), paymentAmount, dto.getUsePt(), OrderType.PgPay.getCode(), dto.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		if (StringUtils.equalsIgnoreCase(AppType.MICROPAY.getValue(), userPayOrders.getTradeType())) {
			BigDecimal noDiscountMoney = userPayOrders.getTotal().subtract(userPayOrders.getUseDiscountMoney());
			if (noDiscountMoney.compareTo(BigDecimal.ZERO) > 0) {
				discountActivityPayBO.setAmount(discountActivityPayBO.getAmount().add(noDiscountMoney));
				discountActivityPayBO.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount().add(noDiscountMoney));
				discountActivityPayBO.setUserPayAfterDiscount(discountActivityPayBO.getUserPayAfterDiscount().add(noDiscountMoney));
				discountActivityPayBO.setRealMoney(discountActivityPayBO.getRealMoney().add(noDiscountMoney));
				log.info("商家實際優惠金額===={}", Func.toJson(discountActivityPayBO));
			}
		}
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) < 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		if (!financeClient.validateBalance(userId, realMoney).getData()) {
			userPayOrders.setTradeStateDesc("余额不足");
			userPayOrders.setTradeState(TradeState.PAY_ERROR.name());
			updateById(userPayOrders);
			if (StringUtils.equalsIgnoreCase(AppType.MICROPAY.getValue(), userPayOrders.getTradeType())) {
				paymentCodeManager.delUserPaymentCode(userId, userPayOrders.getPaymentCode());
			}
			// 回调
			processCallback(PayStatusCodeEnum.NOT_ENOUGH.getCode(), PayStatusCodeEnum.NOT_ENOUGH.getMessage(), userPayOrders, merchantManager);
			return Result.getResponse(PayStatusCodeEnum.NOT_ENOUGH.getCode(), PayStatusCodeEnum.NOT_ENOUGH.getMessage(), outTradeNo);
		}
		paySuccess(userId, userPayOrders, discountActivityPayBO, now);
		// 处理回调
		processCallback(PayStatusCodeEnum.SUCCESS.getCode(), PayStatusCodeEnum.SUCCESS.getMessage(), userPayOrders, merchantManager);
		return Result.createSuccessData(outTradeNo);
	}

	@Override
	public void paySuccess(Long userId, UserPayOrders userPayOrders, DiscountActivityPayBO discountActivityPayBO, LocalDateTime now) {
		String transactionId = IdWorker.getTimeId();
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());
		BigDecimal companyBearMoney = discountActivityPayBO.getCompanyBearMoney();
		BigDecimal ptCompanyBearMoney = discountActivityPayBO.getPtCompanyBearMoney();
		BigDecimal discountMoney = discountActivityPayBO.getDiscountMoney();
		// 優惠券折扣
		userPayOrders.setCouponId(discountActivityPayBO.getCouponId());
		userPayOrders.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		userPayOrders.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		userPayOrders.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());
		// 优惠折扣活动
		userPayOrders.setDiscount(discountMoney);
		userPayOrders.setCompanyBearMoney(companyBearMoney);
		userPayOrders.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());
		userPayOrders.setUserPayAfterDiscount(userPayAfterDiscount);
		userPayOrders.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());
		// PT活动
		userPayOrders.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		userPayOrders.setPtCompanyBearMoney(ptCompanyBearMoney);
		userPayOrders.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());
		// 實際支付金額
		userPayOrders.setMerchantRealMoney(merchantRealMoney);
		userPayOrders.setRealMoney(discountActivityPayBO.getRealMoney());
		userPayOrders.setUserId(userId);
		userPayOrders.setPayType(PayType.PGP.getCode());
		userPayOrders.setTradeState(TradeState.SUCCESS.name());
		userPayOrders.setTradeStateDesc("支付成功");
		userPayOrders.setTransactionId(transactionId);
		userPayOrders.setPayTime(now);
		userPayOrders.setUpdateTime(now);
		this.updateById(userPayOrders);
		DiscountTransactionDTO transactionDTO = new DiscountTransactionDTO();
		transactionDTO.setUserId(userPayOrders.getUserId());
		transactionDTO.setDestId(userPayOrders.getBusinessId());
		transactionDTO.setContent(userPayOrders.getDescription());
		transactionDTO.setRecordId(userPayOrders.getId());
		transactionDTO.setFromMoneyType(MoneyTypeEnum.PG支付出款.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyType(MoneyTypeEnum.PG支付入款.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.商家账户.getCode());
		transactionDTO.setAmount(userPayOrders.getTotal());
		transactionDTO.setIsCreditCard(false);
		transactionDTO.setRealMoney(userPayOrders.getRealMoney());
		transactionDTO.setDiscountMoney(discountMoney);
		transactionDTO.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		transactionDTO.setCompanyBearMoney(companyBearMoney);
		transactionDTO.setPtCompanyBearMoney(ptCompanyBearMoney);
		transactionDTO.setUserPayAfterDiscount(userPayAfterDiscount);
		transactionDTO.setCouponId(userPayOrders.getCouponId());
		transactionDTO.setOrderType(OrderType.PgPay.getCode());
		R transaction = financeClient.discountTransaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isNotEmpty(user)) {
			Long businessId = 0L;
			String businessName = "";
			Business business = PGTalkUserCache.getBusiness(userPayOrders.getBusinessId());
			if (Func.isEmpty(business)) {
				ImUser businessUser = PGTalkUserCache.getImUser(userPayOrders.getBusinessId());
				businessId = businessUser.getId();
				businessName = businessUser.getNickName();
			} else {
				businessId = business.getId();
				businessName = business.getNickName();
			}
			ImMessage msg = msgFactory.thirdConsumeNotice(user, businessId, businessName, userPayOrders.getPayType(), userPayOrders.getRealMoney(), userPayOrders.getPtDiscountMoney(), now);
			producerManger.sendForwardAndStoreMsg(msg, userId);

			if (StringUtils.equalsIgnoreCase(AppType.MICROPAY.getValue(), userPayOrders.getTradeType())) {
				paymentCodeManager.delUserPaymentCode(userId, userPayOrders.getPaymentCode());
				ImMessage successMsg = msgFactory.paymentCodeConsumeNotice(user, businessId, businessName, userPayOrders.getPayType(), userPayOrders.getRealMoney(), userPayOrders.getPtDiscountMoney(), now, PayStatusCodeEnum.SUCCESS.name(), "付款成功");
				producerManger.sendForwardAndStoreMsg(successMsg, userId);
			}
		}
	}

	@Override
	public void processCallback(Integer code, String msg, String orderNo) {
		UserPayOrders userPayOrders = this.getById(orderNo);
		if (Func.isEmpty(userPayOrders)) {
			return;
		}
		MerchantManager merchantManager = ThirdManagerCache.getMerchantManager(userPayOrders.getMchId());
		if (Func.isEmpty(merchantManager)) {
			return;
		}
		processCallback(code, msg, userPayOrders, merchantManager);
	}

    /**
     * 处理回调
     * @param code
     * @param msg
     * @param userPayOrders
     * @param merchantManager
     */
    public void processCallback(Integer code, String msg, UserPayOrders userPayOrders, MerchantManager merchantManager) {
		String notifyUrl = userPayOrders.getNotifyUrl();
		if (Func.isBlank(notifyUrl) || StringUtils.equalsIgnoreCase(AppType.MICROPAY.getValue(), userPayOrders.getTradeType()) ) {
			return;
		}
        asyncTaskExecutor.execute(() -> {
            try {
                retryTemplate.execute(ctx -> {
                    callback(code, msg, userPayOrders, merchantManager);
                    return "success";
                }, ctx -> {
                    log.error("訂單號：{}, 回调地址：{} 重试多次失败:{}", userPayOrders.getOutTradeNo(), userPayOrders.getNotifyUrl(), ctx.getLastThrowable().getMessage());
                    updateCallbackStatus(userPayOrders.getOutTradeNo(), CallbackStatus.CALLBACK_ERROR.getCode(), null);
                    return "fail";
                });
            } catch (Exception e) {
                log.error("支付回调请求失败:" + e.getMessage(), e);
            }
        });
    }

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Map<String,Object> pgPaySuccess(UserPayOrders userPayOrders) {
		userPayOrders.setPayType(PayType.信用卡.getCode());
		userPayOrders.setTradeState(TradeState.SUCCESS.name());
		userPayOrders.setTradeStateDesc("支付成功");
		userPayOrders.setTransactionId(IdWorker.getTimeId());
		LocalDateTime now = LocalDateTime.now();
		userPayOrders.setPayTime(now);
		this.updateById(userPayOrders);
		String description = userPayOrders.getDescription();
		BigDecimal ptDiscountMoney = userPayOrders.getPtDiscountMoney();
		BigDecimal companyBearMoney = userPayOrders.getCompanyBearMoney();
		BigDecimal ptCompanyBearMoney = userPayOrders.getPtCompanyBearMoney();
		BigDecimal discountMoney = userPayOrders.getDiscount();
		BigDecimal userPayAfterDiscount = userPayOrders.getUserPayAfterDiscount();
		BigDecimal total = userPayOrders.getTotal();
		String ordersId = userPayOrders.getId();
		DiscountTransactionDTO transactionDTO = new DiscountTransactionDTO();
		transactionDTO.setUserId(userPayOrders.getUserId());
		transactionDTO.setDestId(userPayOrders.getBusinessId());
		transactionDTO.setContent(description);
		transactionDTO.setRecordId(ordersId);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.PG支付出款.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyType(MoneyTypeEnum.信用卡支付收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.商家账户.getCode());
		transactionDTO.setAmount(total);
		transactionDTO.setIsCreditCard(true);
		transactionDTO.setRealMoney(userPayOrders.getRealMoney());
		transactionDTO.setDiscountMoney(discountMoney);
		transactionDTO.setPtDiscountMoney(ptDiscountMoney);
		transactionDTO.setCompanyBearMoney(companyBearMoney);
		transactionDTO.setPtCompanyBearMoney(ptCompanyBearMoney);
		transactionDTO.setUserPayAfterDiscount(userPayAfterDiscount);
		transactionDTO.setCouponId(userPayOrders.getCouponId());
		transactionDTO.setOrderType(OrderType.PgPay.getCode());
		R transaction = financeClient.discountTransaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
		// 处理回调
		processCallback(PayStatusCodeEnum.SUCCESS.getCode(), PayStatusCodeEnum.SUCCESS.getMessage(), userPayOrders.getId());

		Long userId = userPayOrders.getUserId();
		ImUser user = PGTalkUserCache.getImUser(userId);
		Long businessId = 0L;
		String businessName = "";
		if (Func.isNotEmpty(user)) {
			Business business = PGTalkUserCache.getBusiness(userPayOrders.getBusinessId());
			if (Func.isEmpty(business)) {
				ImUser businessUser = PGTalkUserCache.getImUser(userPayOrders.getBusinessId());
				businessId = businessUser.getId();
				businessName = businessUser.getNickName();
			} else {
				businessId = business.getId();
				businessName = business.getNickName();
			}
			ImMessage msg = msgFactory.thirdConsumeNotice(user, businessId, businessName, userPayOrders.getPayType(), userPayOrders.getRealMoney(), userPayOrders.getPtDiscountMoney(), now);
			producerManger.sendForwardAndStoreMsg(msg, userId);

			if (StringUtils.equalsIgnoreCase(AppType.MICROPAY.getValue(), userPayOrders.getTradeType())) {
				paymentCodeManager.delUserPaymentCode(userId, userPayOrders.getPaymentCode());
			}
		}

		Map<String, Object> order = Maps.newHashMap();
		order.put("description", userPayOrders.getDescription());
		order.put("orderNo", userPayOrders.getOutTradeNo());
		order.put("payment", MoneyFormatUtils.toString(userPayOrders.getTotal()));
		order.put("discountMoney", MoneyFormatUtils.toString(userPayOrders.getDiscount()));
		order.put("couponDiscountMoney",MoneyFormatUtils.toString(userPayOrders.getCouponDiscountMoney()));
		order.put("ptDiscountMoney", MoneyFormatUtils.toString(userPayOrders.getPtDiscountMoney()));
		order.put("realMoney", MoneyFormatUtils.toString(userPayOrders.getRealMoney()));
		order.put("payTime", DateUtils.formatDateTime(userPayOrders.getPayTime()));
		order.put("tradeType", userPayOrders.getTradeType());
		order.put("businessName", businessName);
		return order;
	}

    /**
     * 回调参数
     *
     * @param userPayOrders
     * @param merchantManager
     * @return
     */
    private PayCallbackVO buildPayCallBackVO(Integer code, String msg, UserPayOrders userPayOrders, MerchantManager merchantManager) {
        PayCallbackVO payCallbackVO = new PayCallbackVO();
        payCallbackVO.setCode(code);
        payCallbackVO.setMsg(msg);
        PayOrderCallbackVO payOrderCallbackVO = new PayOrderCallbackVO();
        BeanUtils.copyProperties(userPayOrders, payOrderCallbackVO);
		payOrderCallbackVO.setExpireTime(DateUtils.formatDateTime(userPayOrders.getExpireTime()));
		payOrderCallbackVO.setPayTime(DateUtils.formatDateTime(userPayOrders.getPayTime()));
        payOrderCallbackVO.setPayer(userPayOrders.getUserId().toString());
        String inputData = ApiUtils.encodeData(merchantManager.getDataKey(), JSONObject.toJSONString(payOrderCallbackVO), merchantManager.getAesNew() == 1);
        Map<String, String> params = new HashMap<String, String>();
        params.put("Input_Data", inputData);
        Map<String, String> data = ApiUtils.generateData(merchantManager.getMchId(), merchantManager.getSecretKey(), params);
        payCallbackVO.setResource(data);
        return payCallbackVO;
    }

    /**
     * 更新回调状态
     * @param outTradeNo
     * @param status
     * @param callbackTime
     */
    private void updateCallbackStatus(String outTradeNo, Integer status, Date callbackTime) {
        this.lambdaUpdate().set(UserPayOrders::getCallback, status).set(Objects.nonNull(callbackTime), UserPayOrders::getCallbackTime, callbackTime).eq(UserPayOrders::getOutTradeNo, outTradeNo).update();
    }

    /**
     * 回调
     * @param code
     * @param msg
     * @param userPayOrders
     * @param merchantManager
     * @throws Exception
     */
    private void callback(Integer code, String msg, UserPayOrders userPayOrders, MerchantManager merchantManager) throws Exception {
		String orderNo = userPayOrders.getOutTradeNo();
		String notifyUrl = userPayOrders.getNotifyUrl();
		PayCallbackVO callBackVO = buildPayCallBackVO(code, msg, userPayOrders, merchantManager);
		String json = JSONObject.toJSONString(callBackVO);
		log.info("訂單號：{}, 開始支付回調==={}", orderNo, json);
        String postJson =  HttpRequest.post(notifyUrl).disableSslValidation().bodyString(json)
			.execute()
			.onFailed(((request, e) -> {
				log.error("訂單號：{}, 支付回調異常：{}", orderNo, e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asString);
        if (StringUtils.isBlank(postJson)) {
            log.error("訂單號：{}, 支付回調異常", orderNo);
            updateCallbackStatus(orderNo, CallbackStatus.CALLBACK_ERROR.getCode(), null);
        }
        JSONObject jsonObject = JSONObject.parseObject(postJson);
        String resultCode = jsonObject.getString("code");
        if (PayStatusCodeEnum.SUCCESS.getMessage().equals(resultCode)) {
            log.info("訂單號：{}, 支付回調結果==={}", orderNo, postJson);
            updateCallbackStatus(orderNo, CallbackStatus.CALLBACK_SUCCESS.getCode(), DateUtils.now());
        } else {
            log.error("訂單號：{}, 支付回調異常:{}", orderNo, postJson);
            throw new Exception(String.format("訂單號：%s, 支付回調异常：%s", orderNo, jsonObject.toJSONString()));
        }
    }

    @Override
    public ApiResult queryOrder(PgPayQueryOrderDTO dto) {

        String mchId = dto.getMchId();

        if (StringUtils.isBlank(mchId)) {
            return ApiResult.fail(PayStatusCodeEnum.MCH_NOT_EXISTS);
        }

        if (StringUtils.isAllBlank(dto.getOutTradeNo(), dto.getTransactionId())) {
            return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
        }

        MerchantManager merchantManager = merchantManagerService.getMerchantInfoByMchId(mchId);
        if (Objects.isNull(merchantManager)) {
            return ApiResult.fail(PayStatusCodeEnum.MCH_NOT_EXISTS);
        }

        UserPayOrders userPayOrders = null;

        if (StringUtils.isNotBlank(dto.getTransactionId())) {
            userPayOrders = getPayOrderByTransactionId(dto.getTransactionId(), mchId);
        } else if (StringUtils.isNotBlank(dto.getOutTradeNo())) {
            userPayOrders = getPayOrderByOutTradeNo(dto.getOutTradeNo(), mchId);
        }

        if (Objects.isNull(userPayOrders)) {
            return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_EXIST);
        }

        PayOrderCallbackVO payOrderCallbackVO = new PayOrderCallbackVO();
        BeanUtils.copyProperties(userPayOrders, payOrderCallbackVO);
		payOrderCallbackVO.setPayer(Func.isNotEmpty(userPayOrders.getUserId()) ? userPayOrders.getUserId().toString() : "");
		payOrderCallbackVO.setPayTime(Func.isNotEmpty(userPayOrders.getPayTime()) ? DateUtils.formatDateTime(userPayOrders.getPayTime()) : "");
		payOrderCallbackVO.setExpireTime(DateUtils.formatDateTime(userPayOrders.getExpireTime()));

        return ApiResult.data(payOrderCallbackVO);
    }


    @Override
	@RedisLock(value = "PayOrder:", param = "#dto.outTradeNo")
	@Transactional(rollbackFor = Exception.class)
    public ApiResult closeOrder(PgPayQueryOrderDTO dto) {

        String mchId = dto.getMchId();

        if (StringUtils.isAnyBlank(dto.getOutTradeNo(), mchId)) {
            return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
        }

        MerchantManager merchantManager = merchantManagerService.getMerchantInfoByMchId(mchId);
        if (Objects.isNull(merchantManager)) {
            return ApiResult.fail(PayStatusCodeEnum.MCH_NOT_EXISTS);
        }

		UserPayOrders userPayOrders = getPayOrderByOutTradeNo(dto.getOutTradeNo(), mchId);

		if (Objects.isNull(userPayOrders)) {
			return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_EXIST);
		}

		if (!TradeState.NOT_PAY.name().equals(userPayOrders.getTradeState())) {
			return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_EXIST);
		}

		userPayOrders.setTradeState(TradeState.CLOSED.name());
		userPayOrders.setTradeStateDesc("订单已关闭");
		userPayOrders.setUpdateTime(LocalDateTime.now());
		this.updateById(userPayOrders);

		if (StringUtils.equalsIgnoreCase(AppType.MICROPAY.getValue(), userPayOrders.getTradeType())) {
			paymentCodeManager.delUserPaymentCode(userPayOrders.getUserId(), userPayOrders.getPaymentCode());

			ImUser user = PGTalkUserCache.getImUser(userPayOrders.getUserId());
			ImMessage refresh = msgFactory.refreshQrCodeNotice(user, "PaymentCode");
			producerManger.sendForwardAndStoreMsg(refresh, userPayOrders.getUserId());
		}

		return ApiResult.success(ResultCode.API_SUCCESS);
	}
}
