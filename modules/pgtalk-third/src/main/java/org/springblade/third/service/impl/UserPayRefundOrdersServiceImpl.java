package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.ApiResult;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.UserPayRefundOrdersMapper;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.im.third.entity.UserPayRefundOrders;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.third.enums.TradeState;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.third.model.dto.PgPayQueryRefundDTO;
import org.springblade.third.model.dto.PgPayRefundDTO;
import org.springblade.third.model.enums.CallbackStatus;
import org.springblade.third.model.vo.PayCallbackVO;
import org.springblade.third.model.vo.PayOrderRefundCallbackVO;
import org.springblade.third.service.MerchantManagerService;
import org.springblade.third.service.UserPayOrdersService;
import org.springblade.third.service.UserPayRefundOrdersService;
import org.springblade.third.utils.ApiUtils;
import org.springblade.third.utils.MessageFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 用户退款订单表 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
@Slf4j
@Service
public class UserPayRefundOrdersServiceImpl extends ServiceImpl<UserPayRefundOrdersMapper, UserPayRefundOrders> implements UserPayRefundOrdersService {
    @Autowired
    private MerchantManagerService merchantManagerService;
    @Autowired
    private IFinanceClient financeClient;
    @Autowired
    private UserPayOrdersService userPayOrdersService;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
    @Autowired
    private RetryTemplate retryTemplate;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;


    /**
     * 统计退款总数
     *
     * @author Tyd
     * @date 2020-08-31 14:21
     */
    public BigDecimal sumRefundTotal(String transactionId, String mchId) {
        Map<String, Object> map = this.getMap(Wrappers.<UserPayRefundOrders>query()
                .select("IFNULL(sum(refund_fee),0) as total ").lambda()
                .eq(UserPayRefundOrders::getTransactionId, transactionId)
                .eq(UserPayRefundOrders::getMchId, mchId)
                .eq(UserPayRefundOrders::getRefundState, "SUCCESS")
        );
        return new BigDecimal(map.get("total").toString());
    }

    public List<UserPayRefundOrders> getRefundOrderByOutRefundNo(String outRefundNo, String mchId) {
        return this.lambdaQuery().eq(UserPayRefundOrders::getOutRefundNo, outRefundNo).eq(UserPayRefundOrders::getMchId, mchId).list();
    }

    public List<UserPayRefundOrders> getRefundOrderByRefundId(String refundId, String mchId) {
        return this.lambdaQuery().eq(UserPayRefundOrders::getRefundId, refundId).eq(UserPayRefundOrders::getMchId, mchId).list();
    }

    public List<UserPayRefundOrders> getRefundOrderByOutTradeNo(String outTradeNo, String mchId) {
        return this.lambdaQuery().eq(UserPayRefundOrders::getOutTradeNo, outTradeNo).eq(UserPayRefundOrders::getMchId, mchId).list();

    }

    public List<UserPayRefundOrders> getRefundOrderByTransactionId(String transactionId, String mchId) {
        return this.lambdaQuery().eq(UserPayRefundOrders::getTransactionId, transactionId).eq(UserPayRefundOrders::getMchId, mchId).list();
    }


    /**
     * 退款
     *
     * @author Tyd
     * @date 2020-08-21 14:38
     */
    @Override
	@GlobalTransactional
	@RedisLock(value = "PGPayOrderRefund:", param = "#refundDTO.outRefundNo")
	public ApiResult refund(PgPayRefundDTO refundDTO) {
		if (StringUtils.isAllBlank(refundDTO.getOutTradeNo(), refundDTO.getTransactionId())) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}

		if (StringUtils.isAnyBlank(refundDTO.getMchId(), refundDTO.getOutRefundNo())) {
			return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
		}

		MerchantManager merchantManager = merchantManagerService.getMerchantInfoByMchId(refundDTO.getMchId());
		if (Objects.isNull(merchantManager)) {
			return ApiResult.fail(PayStatusCodeEnum.MCH_NOT_EXISTS);
		}

		List<UserPayRefundOrders> refundOrders = getRefundOrderByOutRefundNo(refundDTO.getOutRefundNo(), refundDTO.getMchId());

		if (Func.isNotEmpty(refundOrders) || refundOrders.size() > 0) {
			return ApiResult.fail(PayStatusCodeEnum.OUT_REFUND_NO_USED);
		}

		UserPayOrders userPayOrders = null;

		if (StringUtils.isNotBlank(refundDTO.getTransactionId())) {
			userPayOrders = userPayOrdersService.getPayOrderByTransactionId(refundDTO.getTransactionId(), refundDTO.getMchId());
		} else if (StringUtils.isNotBlank(refundDTO.getOutTradeNo())) {
			userPayOrders = userPayOrdersService.getPayOrderByOutTradeNo(refundDTO.getOutTradeNo(), refundDTO.getMchId());
		}

		if (Func.isNull(userPayOrders)) {
			return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_EXIST);
		}

		if (!TradeState.SUCCESS.name().equals(userPayOrders.getTradeState())) {
			return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_READY);
		}

		// 用戶實付金額
		BigDecimal realMoney = userPayOrders.getRealMoney();

		// 商家實收金額
		BigDecimal merchantRealMoney = userPayOrders.getMerchantRealMoney();

		BigDecimal balance = financeClient.getBalance(userPayOrders.getBusinessId(), WalletAccountEnum.商家账户).getData();

		if (merchantRealMoney.compareTo(balance) > 0 && realMoney.compareTo(balance) > 0) {
			return ApiResult.fail(PayStatusCodeEnum.NOT_ENOUGH);
		}

		return processRefund(refundDTO, userPayOrders, merchantManager);
    }

    /**
     * 处理退款
     *
     * @author Tyd
     * @date 2020-08-31 11:38
     */
    private ApiResult processRefund(PgPayRefundDTO refundDTO, UserPayOrders userPayOrders, MerchantManager merchantManager) {

        String refundId = IdWorker.getTimeId();

		BigDecimal merchantRealMoney = userPayOrders.getMerchantRealMoney();
		BigDecimal ptDiscountMoney = userPayOrders.getPtDiscountMoney();
		BigDecimal realMoney = userPayOrders.getRealMoney();

		UserPayRefundOrders refundOrders = new UserPayRefundOrders();
		refundOrders.setId(IdWorker.getIdStr());
		refundOrders.setTotalFee(userPayOrders.getTotal());
		refundOrders.setRefundFee(realMoney);
		refundOrders.setRefundPtFee(ptDiscountMoney);
		refundOrders.setMerchantRefundFee(merchantRealMoney);
		refundOrders.setMchId(refundDTO.getMchId());
		refundOrders.setTransactionId(userPayOrders.getTransactionId());
		Long userId = userPayOrders.getUserId();
		refundOrders.setUserId(userId);
		refundOrders.setBusinessId(userPayOrders.getBusinessId());
		refundOrders.setOutTradeNo(userPayOrders.getOutTradeNo());
		refundOrders.setOutRefundNo(refundDTO.getOutRefundNo());
		refundOrders.setNotifyUrl(refundDTO.getNotifyUrl());
		refundOrders.setRefundDesc(refundDTO.getRefundDesc());
		refundOrders.setRefundId(refundId);
		refundOrders.setCallback(CallbackStatus.CALLBACK_WAIT.getCode());
		refundOrders.setRefundState(TradeState.SUCCESS.name());
		Date now = DateUtils.now();
		refundOrders.setCreateTime(now);
		refundOrders.setUpdateTime(now);
		save(refundOrders);

		R<Long> businessRefund = financeClient.singleTransaction(userPayOrders.getBusinessId(), userId, merchantRealMoney, userPayOrders.getDescription(), "商戶退款", refundId, -1, WalletAccountEnum.商家账户.getCode(), MoneyTypeEnum.PG支付退款出款.getCode());
		if (!businessRefund.isSuccess()) {
			throw new ServiceException(businessRefund.getMsg());
		}

		R<Long> userRefund = financeClient.singleTransaction(userId, userPayOrders.getBusinessId(), realMoney, userPayOrders.getDescription(), "商戶退款", refundId, 1, WalletAccountEnum.普通账户.getCode(), MoneyTypeEnum.PG支付退款入款.getCode());
		if (!userRefund.isSuccess()) {
			throw new ServiceException(userRefund.getMsg());
		}

		// PT退還
		if (ptDiscountMoney.compareTo(BigDecimal.ZERO) > 0) {
			R<Long> userPtRefund = financeClient.singleTransaction(userId, userPayOrders.getBusinessId(), ptDiscountMoney, userPayOrders.getDescription(), "商戶退款", refundId, 1, WalletAccountEnum.PT账户.getCode(), MoneyTypeEnum.PT退還.getCode());
			if (!userPtRefund.isSuccess()) {
				throw new ServiceException(userPtRefund.getMsg());
			}
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		String businessName;
		Business business = PGTalkUserCache.getBusiness(userPayOrders.getBusinessId());
		if (Func.isEmpty(business)) {
			ImUser businessUser = PGTalkUserCache.getImUser(userPayOrders.getBusinessId());
			businessName = businessUser.getNickName();
		} else {
			businessName = business.getNickName();
		}
		ImMessage successMsg = msgFactory.pgPayConsumeRefundNotice(user, businessName, userPayOrders.getRealMoney(), userPayOrders.getPtDiscountMoney(), now);
		producerManger.sendForwardAndStoreMsg(successMsg, userId);

		// 处理回调
        processCallback(refundOrders, merchantManager);

        return ApiResult.data(refundId);
    }

    /**
     * 处理回调
     * @param refundOrders
     * @param merchantManager
     */
    private void processCallback(UserPayRefundOrders refundOrders, MerchantManager merchantManager) {
        asyncTaskExecutor.execute(() -> {
            try {
                retryTemplate.execute(ctx -> {
                    callback(refundOrders, merchantManager);
                    return "success";
                }, ctx -> {
                    log.error("訂單號：{}, 回调地址：{} 重试多次失败", refundOrders.getRefundId(), refundOrders.getNotifyUrl());
                    updateCallbackStatus(refundOrders.getRefundId(), CallbackStatus.CALLBACK_ERROR.getCode(), null);
                    return "fail";
                });
            } catch (Exception e) {
                log.error("退款回调请求失败:" + e.getMessage(), e);
            }
        });
    }

    /**
     * 回调参数
     *
     * @param payRefundOrders
     * @param merchantManager
     * @return
     */
    private PayCallbackVO buildPayCallBackVO(UserPayRefundOrders payRefundOrders, MerchantManager merchantManager) {
        PayCallbackVO payCallbackVO = new PayCallbackVO();
        payCallbackVO.setCode(PayStatusCodeEnum.SUCCESS.getCode());
        payCallbackVO.setMsg(PayStatusCodeEnum.SUCCESS.getMessage());
        PayOrderRefundCallbackVO orderRefundCallbackVO = new PayOrderRefundCallbackVO();
        BeanUtils.copyProperties(payRefundOrders, orderRefundCallbackVO);
		orderRefundCallbackVO.setRealFee(payRefundOrders.getRefundFee());
        String inputData = ApiUtils.encodeData(merchantManager.getDataKey(), JSONObject.toJSONString(orderRefundCallbackVO), merchantManager.getAesNew() == 1);
        Map<String, String> params = Maps.newHashMap();
        params.put("Input_Data", inputData);
        Map<String, String> data = ApiUtils.generateData(merchantManager.getMchId(), merchantManager.getSecretKey(), params);
        payCallbackVO.setResource(data);
        return payCallbackVO;
    }

    /**
     * 更新回调状态
     * @param refundId
     * @param status
     * @param callbackTime
     */
    private void updateCallbackStatus(String refundId, Integer status, Date callbackTime) {
        this.lambdaUpdate().set(UserPayRefundOrders::getCallback, status).set(Objects.nonNull(callbackTime), UserPayRefundOrders::getCallbackTime, callbackTime).eq(UserPayRefundOrders::getRefundId, refundId).update();
    }

    /**
     * 回调
     * @param payRefundOrders
     * @param merchantManager
     * @throws Exception
     */
    private void callback(UserPayRefundOrders payRefundOrders, MerchantManager merchantManager) throws Exception {
        PayCallbackVO payCallbackVO = buildPayCallBackVO(payRefundOrders, merchantManager);
        String orderNo = payRefundOrders.getRefundId();
        String notifyUrl = payRefundOrders.getNotifyUrl();
        String json = JSONObject.toJSONString(payCallbackVO);
        log.info("訂單號：{}, 開始退款回調==={}", orderNo, json);
        String postJson = HttpRequest.post(notifyUrl).disableSslValidation().bodyString(json).execute().asString();
        if (StringUtils.isBlank(postJson)) {
            log.info("訂單號：{}, 退款回調異常", orderNo);
            updateCallbackStatus(orderNo, CallbackStatus.CALLBACK_ERROR.getCode(), null);
        }
        JSONObject jsonObject = JSONObject.parseObject(postJson);
        String resultCode = jsonObject.getString("code");
        if (PayStatusCodeEnum.SUCCESS.getMessage().equals(resultCode)) {
            log.info("訂單號：{}, 退款回調結果==={}", orderNo, postJson);
            updateCallbackStatus(orderNo, CallbackStatus.CALLBACK_SUCCESS.getCode(), DateUtils.now());
        } else {
            log.error("訂單號：{}, 退款回調異常:{}", orderNo, postJson);
            throw new Exception(String.format("訂單號：%s, 退款回調异常：%s", orderNo, postJson));
        }
    }

    @Override
    public ApiResult queryRefund(PgPayQueryRefundDTO dto) {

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
        List<UserPayRefundOrders> userPayRefundOrders = Lists.newArrayList();
        if (StringUtils.isNotBlank(dto.getTransactionId())) {
            userPayRefundOrders = getRefundOrderByTransactionId(dto.getTransactionId(), mchId);
        } else if (StringUtils.isNotBlank(dto.getOutTradeNo())) {
            userPayRefundOrders = getRefundOrderByOutTradeNo(dto.getOutTradeNo(), mchId);
        } else if (StringUtils.isNotBlank(dto.getOutRefundNo())) {
            userPayRefundOrders = getRefundOrderByOutRefundNo(dto.getOutRefundNo(), mchId);
        } else if (StringUtils.isNotBlank(dto.getRefundId())) {
            userPayRefundOrders = getRefundOrderByRefundId(dto.getRefundId(), mchId);
        }
        if (userPayRefundOrders.isEmpty() && userPayRefundOrders.size() == 0) {
            return ApiResult.fail(PayStatusCodeEnum.ORDER_NOT_EXIST);
        }
        List<PayOrderRefundCallbackVO> list = Lists.newLinkedList();
        for (UserPayRefundOrders userPayRefundOrder : userPayRefundOrders) {
            PayOrderRefundCallbackVO orderRefundCallbackVO = new PayOrderRefundCallbackVO();
            BeanUtils.copyProperties(userPayRefundOrder, orderRefundCallbackVO);
            list.add(orderRefundCallbackVO);
        }
        return ApiResult.data(list);
    }
}
