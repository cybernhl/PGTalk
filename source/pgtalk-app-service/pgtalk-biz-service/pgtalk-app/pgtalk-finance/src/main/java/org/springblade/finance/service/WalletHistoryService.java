package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.entity.WalletHistory;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface WalletHistoryService extends IService<WalletHistory> {


    /**
     * 明细汇总
     *
     * @param userId
     * @param moneyType
     * @return
     */
    BigDecimal sumWalletHistory(long userId, int moneyType);

    /**
     * 获取账单
     * @param userId
     * @param pageNo
     * @param walletType
     * @return
     */
    Result getWalletHistory(long userId, int pageNo, int walletType, String version);

	/**
	 * 统计当月消费
	 * @param userId
	 * @return
	 */
	BigDecimal sumConsumptionMoneyByMonth(Long userId);

	/**
	 * 统计某个时间段消费
	 * @param userId
	 * @return
	 */
	BigDecimal sumConsumptionMoney(Long userId, Long startTime, Long endTime);

    BigDecimal sumConsumptionMoney(List<Long> userIds, Long startTime, Long endTime);

    Result getLiveWalletHistory(Long loginUserId, int pageNo);
}
