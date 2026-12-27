package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.service.WalletHistoryService;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.vo.WalletHistoryVO;
import org.springblade.im.mapper.WalletHistoryMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class WalletHistoryServiceImpl extends ServiceImpl<WalletHistoryMapper, WalletHistory> implements WalletHistoryService {

    @Override
    public BigDecimal sumWalletHistory(long userId, int moneyType) {
        Map<String, Object> map = this.getMap(Wrappers.<WalletHistory>query()
                .select("IFNULL(sum(amount),0) as total ").lambda()
                .eq(WalletHistory::getUserId, userId)
                .eq(WalletHistory::getMoneyType, moneyType));
        return new BigDecimal(map.get("total").toString());
    }

    /**
     * 获取账单
     *
     * @param userId
     * @return
     */
    @Override
    public Result<PgPage<WalletHistoryVO>> getWalletHistory(long userId, int pageNo, int walletType, String version) {
        IPage<WalletHistoryVO> page = new Page<>(pageNo, 20);
		page.setRecords(baseMapper.selectWalletHistoryPage(page, Wrappers.<WalletHistoryVO>lambdaQuery()
                .eq(WalletHistory::getUserId, userId)
				.and(wq -> wq.eq(WalletHistory::getWalletType, walletType)
					.or(walletType == 0).eq(walletType == 0,WalletHistory::getWalletType, WalletAccountEnum.PT账户.getCode())
						.or(Func.isNotBlank(version)).eq(walletType == 0, WalletHistory::getWalletType, WalletAccountEnum.钻石账户.getCode())
				)
                .orderByDesc(WalletHistory::getOccurTime)));
        return Result.createSuccessData(PgPage.of(page));
    }

    @Override
    public BigDecimal sumConsumptionMoneyByMonth(Long userId) {
		LocalDateTime now = LocalDateTime.now();
		Long startTime = DateUtils.getStartTime(now.with(TemporalAdjusters.firstDayOfMonth())).toInstant(ZoneOffset.of("+8")).toEpochMilli();
		Long endTime = DateUtils.getEndTime(now.with(TemporalAdjusters.lastDayOfMonth())).toInstant(ZoneOffset.of("+8")).toEpochMilli();
		return sumConsumptionMoney(userId, startTime, endTime);
    }

	@Override
	public BigDecimal sumConsumptionMoney(Long userId, Long startTime, Long endTime) {
		List<Long> list = Lists.newArrayList();
		list.add(userId);
		return sumConsumptionMoney(list, startTime, endTime);
	}

	@Override
	public BigDecimal sumConsumptionMoney(List<Long> userIds, Long startTime, Long endTime) {
		return baseMapper.sumConsumptionMoneyTotal(userIds, startTime, endTime);
	}

    @Override
    public Result getLiveWalletHistory(Long loginUserId, int pageNo) {
		IPage<WalletHistoryVO> page = new Page<>(pageNo, 20);
		page.setRecords(baseMapper.selectWalletHistoryPage(page, Wrappers.<WalletHistoryVO>lambdaQuery()
			.eq(WalletHistory::getUserId, loginUserId)
			.and(item -> item.eq(WalletHistory::getWalletType, WalletAccountEnum.直播账户.getCode()).or().eq(WalletHistory::getWalletType, WalletAccountEnum.直播钻石账户.getCode()))
			.orderByDesc(WalletHistory::getOccurTime)));
		return Result.createSuccessData(PgPage.of(page));
    }
}
