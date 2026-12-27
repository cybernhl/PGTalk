package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisLockDefaultConstant;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Exceptions;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.dto.OrderDTO;
import org.springblade.im.finance.entity.RechargeRecord;
import org.springblade.im.finance.enums.ThirdType;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.feign.IRechargeClient;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserAuths;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.im.user.feign.IUserThirdAuthClient;
import org.springblade.system.cache.ParamCache;
import org.springblade.third.sender.FanoutSender;
import org.springblade.third.service.ThirdAccessService;
import org.springblade.third.service.ThirdRechargeService;
import org.springblade.third.utils.ApiUtils;
import org.springblade.third.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author Tyd
 * @date 2020/12/01 11:04
 */
@Slf4j
@Service
public class ThirdRechargeServiceImpl implements ThirdRechargeService {

    @Autowired
    private IFinanceClient financeClient;
    @Autowired
    private MessageFactory msgFactory;
    @Autowired
    private IAppUserClient appUserClient;
    @Autowired
    private ProducerManger producerManger;
    @Autowired
    private RedisLockClient redisLockClient;
    @Autowired
    private IRechargeClient rechargeClient;
	@Autowired
	private ThirdAccessMethodConfiguration thirdAccessMethodConfiguration;
	@Autowired
	private IUserThirdAuthClient userThirdAuthClient;
	@Autowired
	private FanoutSender fanoutSender;

	/**
	 * 初始化
	 *
	 * @author Tyd
	 * @date 2020/3/11 21:54
	 */
	@Override
	public Result getMain(long userId, String type) {

		ThirdAccessService thirdAccessService = thirdAccessMethodConfiguration.getThirdAccessService(type);

		if (Objects.isNull(thirdAccessService)) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}

		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(userId,type);
		if (!userThirdAuth.isSuccess()) {
			return Result.createSimpleSuccess(2, TipConstant.UN_AUTHORIZED);
		}
		UserAuths auths = userThirdAuth.getData();

		String rechargeConfig = ParamCache.getValue(SysConfigEnum.充值货币.getCode());

		if (Func.isBlank(rechargeConfig)) {
			return Result.createFail(TipConstant.RECHARGE_DISABLED);
		}

		String[] currencyArray = rechargeConfig.split(",");

		List<String> currencyList = Lists.newLinkedList(Arrays.asList(currencyArray));

		Object assetList = null;

		if (ThirdType.isVenus(type)) {
			assetList = getAssetList(userId, type, currencyList);
		} else {
			return Result.createFail(TipConstant.NOT_OPEN);
		}

		List<Map<String, Object>> currencyExchangeList = Lists.newLinkedList();

		currencyList.stream().forEach(item ->{

			Map<String, Object> map = Maps.newHashMap();
			map.put("targetCoin", item);
			map.put("exchangeRate", MoneyFormatUtils.toString(thirdAccessService.processingExchangeRate(item)));

			currencyExchangeList.add(map);
		});

		Map<String, Object> resultMap = Maps.newHashMap();
		resultMap.put("assetList", assetList);
		resultMap.put("currencyExchangeList", currencyExchangeList);

		return Result.createSuccessData(resultMap);
	}
	/**
	 * 资产列表
	 *
	 * @author Tyd
	 * @date 2020/3/11 21:54
	 */
	private Object getAssetList(long userId, String type, List<String> collect) {

		Result balance = thirdAccessMethodConfiguration.getThirdAccessService(type).getBalance(userId, collect);
		log.info("第三方请求资产数据:{}",JSONObject.toJSONString(balance));
		if (balance.getCode() != 1) {
			return Lists.newLinkedList();
		}

		JSONObject jsonObject = JSONObject.parseObject(balance.getData().toString());

		JSONArray assetList = jsonObject.getJSONArray("assetList");

		return assetList;
	}

	@Override
	@Transactional
	public Result recharge(OrderDTO dto) {
		ThirdAccessService thirdAccessService = thirdAccessMethodConfiguration.getThirdAccessService(dto.getType());
		if (Objects.isNull(thirdAccessService)) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		return thirdAccessService.exchange(dto);
	}



	@Override
	@GlobalTransactional
    public ApiResult recharge(String data) {
        Map<String, String> resultMap = ApiUtils.toMap(data);
        String transactionId = resultMap.get("transaction_Id");
        String uid = resultMap.get("uid");
        String currency = resultMap.get("currency");
        BigDecimal amount = new BigDecimal(resultMap.get("amount"));
        BigDecimal realAmount = new BigDecimal(resultMap.get("realAmount"));
        BigDecimal exchangeRate = new BigDecimal(resultMap.get("exchangeRate"));
        BigDecimal fee = new BigDecimal(resultMap.get("fee"));
        String country = resultMap.get("country");
        String phone = resultMap.get("phone");
        phone = phone.replaceFirst("^0*", "");
        String mobile = "+" + country + phone;
		R<ImUser> imUser = appUserClient.findUserByPhone(mobile);
        if (!imUser.isSuccess()) {
			return ApiResult.fail(TipConstant.USER_NOT_EXIT);
		}
		ImUser user = imUser.getData();
		if (BigDecimal.ZERO.compareTo(realAmount) > 0) {
            return ApiResult.fail(PayStatusCodeEnum.PARAM_ERROR);
        }
        Long userId = user.getId();

        String lockName = "RechargeLock:" + userId;
		long waitTime = RedisLockDefaultConstant.WAIT_TIME;
		long leaseTime = RedisLockDefaultConstant.LEASE_TIME;
		TimeUnit timeUnit = RedisLockDefaultConstant.TIMEUNIT;
        LockType lockType = LockType.FAIR;
        try {
        	boolean tryLock = redisLockClient.tryLock(lockName, lockType, waitTime, leaseTime, timeUnit);
        	if (tryLock) {
				BigDecimal balance = financeClient.getBalance(userId).getData();
				String remark = String.format("金砖充值：扣除 %s %s", amount.toPlainString(), currency);
				// 保存充值记录表
				RechargeRecord rechargeRecord = new RechargeRecord();
				rechargeRecord.setTransactionId(transactionId);
				rechargeRecord.setUserId(userId);
				rechargeRecord.setAmount(realAmount);
				rechargeRecord.setMoney(amount);
				rechargeRecord.setExchangeRate(exchangeRate);
				rechargeRecord.setSource("jz");
				rechargeRecord.setRemark(remark);
				rechargeRecord.setSourceId(uid);
				rechargeRecord.setHandlingFee(fee);
				rechargeRecord.setCurrency(currency);
				rechargeRecord.setInitBalance(balance);
				rechargeRecord.setCurrentBalance(balance.add(realAmount));
				rechargeRecord.setStatus(1);
				rechargeRecord.setCreateTime(System.currentTimeMillis());
				rechargeRecord.setUpdateTime(System.currentTimeMillis());
				R rechargeTransaction = financeClient.rechargeTransaction(rechargeRecord);
				if (!rechargeTransaction.isSuccess()) {
					log.error("金砖充值失败==={}", rechargeTransaction.getMsg());
					throw new ServiceException(rechargeTransaction.getMsg());
				}
				// 充值通知
				ImMessage msg =  msgFactory.rechargeNotice(userId, "jz", realAmount,user);
				producerManger.sendForwardAndStoreMsg(msg, userId);
				fanoutSender.sendRechargeMsg(user);
//					executor.execute(() -> {
//						// 處理推薦活動
//						try {
//							activityConsumerClient.handlingRecommendedActivities(userId);
//
//						} catch (Exception e) {
//							log.error(e.getMessage(),e);
//						}
//					});
				return ApiResult.success(TipConstant.RECHARGE_SUCCESS);
			}
        } catch (InterruptedException e) {
        	throw Exceptions.unchecked(e);
        } finally {
        	redisLockClient.unLock(lockName, lockType);
        }
		return ApiResult.fail(TipConstant.RECHARGE_ERROR);
    }
}
