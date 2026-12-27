package org.springblade.im.service.impl;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.model.vo.MerchantDetailVO;
import org.springblade.im.model.vo.MerchantStatisticsVO;
import org.springblade.im.service.IBusinessManagerService;
import org.springblade.im.service.IWalletHistoryService;
import org.springblade.im.service.IWalletService;
import org.springframework.stereotype.Service;


/**
 * 商家管理
 *
 * @author Tyd
 * @date 2020/08/03 16:52
 */
@Service
@AllArgsConstructor
public class BusinessManagerServiceImpl implements IBusinessManagerService {

	private IWalletHistoryService walletHistoryService;

	private IWalletService walletService;


	/**
	 * 商家详情
	 *
	 * @author Tyd
	 * @date 2020-08-03 16:38
	 */
	@Override
	public R<MerchantDetailVO> merchantDetail(Long userId) {
		MerchantDetailVO detailVO = new MerchantDetailVO();
		detailVO.setMoney(walletService.getMoney(userId));
		detailVO.setTotalIncome(walletHistoryService.sumIncomeAndExpenses(userId, IncomeAndExpenses.收入.getCode(), 0, 0));
		detailVO.setTotalExpenses(walletHistoryService.sumIncomeAndExpenses(userId, IncomeAndExpenses.支出.getCode(), 0, 0));
		return R.data(detailVO);
	}

	/**
	 * 商家统计
	 *
	 * @author Tyd
	 * @date 2020-08-03 16:38
	 */
	public R<MerchantStatisticsVO> merchantStatistics(Long userId) {
		MerchantStatisticsVO detailVO = new MerchantStatisticsVO();
		detailVO.setTodayTotalIncome(walletHistoryService.sumIncomeAndExpenses(userId, IncomeAndExpenses.收入.getCode(), 0, 0));
		return R.data(detailVO);
	}
}
