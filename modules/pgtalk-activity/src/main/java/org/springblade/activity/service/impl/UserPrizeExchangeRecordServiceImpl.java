package org.springblade.activity.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import io.seata.spring.annotation.GlobalTransactional;
import org.apache.commons.lang3.StringUtils;
import org.springblade.activity.model.dto.UserPrizeExchangeDTO;
import org.springblade.activity.service.ActivityPrizeExchangeService;
import org.springblade.activity.service.UserActivityPrizeService;
import org.springblade.activity.service.UserPrizeExchangeRecordService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.activity.entity.ActivityPrizeExchange;
import org.springblade.im.activity.entity.ExchangeCondition;
import org.springblade.im.activity.entity.UserActivityPrize;
import org.springblade.im.activity.entity.UserPrizeExchangeRecord;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.UserPrizeExchangeRecordMapper;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 用户奖品兌換记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class UserPrizeExchangeRecordServiceImpl extends ServiceImpl<UserPrizeExchangeRecordMapper, UserPrizeExchangeRecord> implements UserPrizeExchangeRecordService {

    @Autowired
    private UserActivityPrizeService userActivityPrizeService;

    @Autowired
    private IAppUserClient appUserClient;

    @Autowired
    private IFinanceClient financeClient;

    @Autowired
    private ActivityPrizeExchangeService activityPrizeExchangeService;

    @Override
    public Result<PgPage<Map<String,Object>>> getExchangeRecord(Long userId, Integer status, Integer pageNo) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Map<String,Object>> recordPage = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNo, 10);
        List<Map<String,Object>> list = baseMapper.selectRecordList(userId, status, recordPage);
        return Result.createSuccessData(PgPage.of(recordPage.setRecords(list)));
    }

    /**
     * 執行兌換
     *
     * @author Tyd
     * @date 2020/5/11 11:55
     */
    @Override
    @GlobalTransactional
    public Result exchange(UserPrizeExchangeDTO exchangeRecord) {
        if (StringUtils.isBlank(exchangeRecord.getContactPerson())) {
            return Result.createFail(TipConstant.NAME_EMPTY);
        }
        if (StringUtils.isBlank(exchangeRecord.getContactNumber())) {
            return Result.createFail(TipConstant.MOBILE_EMPTY);
        }
        if (Objects.isNull(exchangeRecord.getPrizeId())) {
            return Result.createFail(TipConstant.PRIZE_EMPTY);
        }
        if (StringUtils.isBlank(exchangeRecord.getPayPwd())) {
            return Result.createFail(TipConstant.PAY_PWD_EMPTY);
        }
		R validatePayPwd = appUserClient.validatePayPwd(exchangeRecord.getUserId(), exchangeRecord.getPayPwd());
		if (!validatePayPwd.isSuccess()) {
			Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
        ActivityPrizeExchange activityPrizeExchange = activityPrizeExchangeService.getById(exchangeRecord.getPrizeId());
        if (Objects.isNull(activityPrizeExchange) || activityPrizeExchange.getStatus() != 1) {
            return Result.createFail(TipConstant.PRIZE_NOT_EXIT);
        }
        if (activityPrizeExchange.getRemainNum() == 0) {
            return Result.createFail(TipConstant.PRIZE_INVENTORY_SHORTAGE);
        }
        ExchangeCondition exchangeCondition = JSONObject.parseObject(activityPrizeExchange.getExchangeCondition(), ExchangeCondition.class);
        Long userId = exchangeRecord.getUserId();
        BigDecimal price = activityPrizeExchange.getPrice();
        List<ExchangeCondition.Prize> prizes = exchangeCondition.getPrizes();
        List<UserActivityPrize> userPrizeList = userActivityPrizeService.getUserPrizeByUserId(userId);
        List<UserActivityPrize> userActivityPrizeList = Lists.newLinkedList();
        for (ExchangeCondition.Prize prize : prizes) {
            for (UserActivityPrize userActivityPrize : userPrizeList) {
                if (prize.getPrize().equals(userActivityPrize.getPrize()) && userActivityPrize.getAmount() >= prize.getAmount()) {
                    userActivityPrizeList.add(userActivityPrize);
                    break;
                }
            }
        }
        if (userActivityPrizeList.size() != prizes.size()) {
            return Result.createFail(TipConstant.INSUFFICIENT_QUANTITY);
        }
        boolean flag = Objects.nonNull(price) && price.compareTo(BigDecimal.ZERO) > 0;
        if (flag) {
            BigDecimal balance = financeClient.getBalance(userId).getData();
            if (balance.compareTo(price) < 0) {
                return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
            }
        }
        if (userActivityPrizeList.size() == prizes.size()) {
            for (ExchangeCondition.Prize prize : prizes) {
                for (UserActivityPrize imUserActivityPrize : userActivityPrizeList) {
                    if (prize.getPrize().equals(imUserActivityPrize.getPrize())) {
                        imUserActivityPrize.setAmount(imUserActivityPrize.getAmount() - prize.getAmount());
                        userActivityPrizeService.updateById(imUserActivityPrize);
                    }
                }
            }
        }
		String historyId = "";
		if (flag) {
			R<Long> singleTransaction = financeClient.singleTransaction(userId, userId, price, activityPrizeExchange.getPrizeName(), "", -1, WalletAccountEnum.普通账户.getCode(), MoneyTypeEnum.奖品兑换.getCode());
			if (!singleTransaction.isSuccess()) {
				throw new ServiceException(singleTransaction.getMsg());
			}
			historyId = singleTransaction.getData().toString();
		}
		// 扣除庫存
		activityPrizeExchange.setRemainNum(activityPrizeExchange.getRemainNum() - 1);
		activityPrizeExchangeService.updateById(activityPrizeExchange);
		// 記錄
		UserPrizeExchangeRecord userPrizeExchangeRecord = new UserPrizeExchangeRecord();
		userPrizeExchangeRecord.setUserRemark(exchangeRecord.getUserRemark());
		userPrizeExchangeRecord.setContactPerson(exchangeRecord.getContactPerson());
		userPrizeExchangeRecord.setContactNumber(exchangeRecord.getContactNumber());
		userPrizeExchangeRecord.setPrice(activityPrizeExchange.getPrice());
		userPrizeExchangeRecord.setUserId(exchangeRecord.getUserId());
		userPrizeExchangeRecord.setPrice(price);
		userPrizeExchangeRecord.setStatus(0);
		userPrizeExchangeRecord.setPrizeId(activityPrizeExchange.getId());
		userPrizeExchangeRecord.setPrizeName(activityPrizeExchange.getPrizeName());
		userPrizeExchangeRecord.setPrizeImage(activityPrizeExchange.getPrizeImage());
		userPrizeExchangeRecord.setExchangeCondition(exchangeCondition);
		userPrizeExchangeRecord.setCreateTime(DateUtil.now());
		userPrizeExchangeRecord.setUpdateTime(DateUtil.now());
		userPrizeExchangeRecord.setAssociateId(historyId);
		this.save(userPrizeExchangeRecord);
		return Result.createSimpleSuccess(TipConstant.EXCHANGE_SUCCESS);
    }
}
