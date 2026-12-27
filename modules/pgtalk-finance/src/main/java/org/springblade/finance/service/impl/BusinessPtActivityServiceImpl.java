package org.springblade.finance.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.tool.utils.CollectionUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.bo.PtActivityConfigBO;
import org.springblade.finance.model.vo.BusinessActivityVO;
import org.springblade.finance.service.BusinessPtActivityService;
import org.springblade.finance.service.WalletService;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.bo.PtDiscountRuleBO;
import org.springblade.im.finance.entity.BusinessPtActivity;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.mapper.BusinessPtActivityMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * 活动PT 服务实现类
 *
 * @author Tyd
 * @date 2021/09/02 11:22
 */
@Slf4j
@Service
public class BusinessPtActivityServiceImpl extends ServiceImpl<BusinessPtActivityMapper, BusinessPtActivity> implements BusinessPtActivityService {

	@Autowired
	private WalletService walletService;

	@Override
	public PtActivityConfigBO getLatestBusinessPtActivityList(long businessId) {
		Date now = DateUtils.now();
		List<BusinessPtActivity> activityList = lambdaQuery()
			.eq(BusinessPtActivity::getStatus, IsEnable.enabled.getCode())
			.le(BusinessPtActivity::getStartTime, now)
			.ge(BusinessPtActivity::getEndTime, now)
			.apply("FIND_IN_SET({0},participant)", businessId)
			.orderByDesc(BusinessPtActivity::getCreateTime)
			.list();
		if (CollectionUtil.isEmpty(activityList)) {
			return getGlobalPtActivity(businessId);
		}
		for (BusinessPtActivity activity : activityList) {
			String discountRule = activity.getDiscountRule();
			List<PtDiscountRuleBO> ptDiscountRuleBO = JSON.parseArray(discountRule, PtDiscountRuleBO.class);
			PtActivityConfigBO ptActivityConfigBO = ptDiscountRuleBO.stream()
				.filter(item -> DateUtils.isInTime(item.getBeginTime() + "-" + item.getFinishTime(), now))
				.max(Comparator.comparing(PtDiscountRuleBO::getPtProportion))
				.map(result -> new PtActivityConfigBO()
					.setActivityId(activity.getId())
					.setStatus(activity.getStatus())
					.setPtProportion(result.getPtProportion())
					.setBusinessProportion(result.getBusinessProportion()))
				.orElse(null);
			if (Func.isEmpty(ptActivityConfigBO)) {
				continue;
			}
			return ptActivityConfigBO;
		}
		return getGlobalPtActivity(businessId);
	}

	@Override
	public BusinessActivityVO getActivityInfo(long userId, long businessId) {
		Business business = PGTalkUserCache.getBusiness(businessId);
		if (Func.isEmpty(business)) {
			return new BusinessActivityVO()
				.setStatus(0)
				.setPtMoney(BigDecimal.ZERO)
				.setPtProportion(0);
		}

		PtActivityConfigBO businessPtActivity = getLatestBusinessPtActivityList(businessId);
		BigDecimal balance = walletService.getBalance(userId, WalletAccountEnum.PT账户);
		return new BusinessActivityVO()
			.setStatus(businessPtActivity.getStatus())
			.setPtProportion(businessPtActivity.getPtProportion())
			.setPtMoney(balance);
	}

	private PtActivityConfigBO getGlobalPtActivity(Long businessId) {
		PtActivityConfigBO activityVO = new PtActivityConfigBO();
		Boolean isEnablePtActivity = Func.toBoolean(ParamCache.getValue(ParamConstant.IS_ENABLE_PT_ACTIVITY), false);
		if (isEnablePtActivity) {
			int ptProportionRatio = Func.toInt(ParamCache.getValue(ParamConstant.PT_PROPORTION_RATIO), 0);
			int businessProportion = Func.toInt(ParamCache.getValue(ParamConstant.BUSINESS_PROPORTION_RATIO), 0);
			List<Long> list = Func.toLongList(ParamCache.getValue(ParamConstant.NO_PARTICIPATE_PT_PROPORTION_MERCHANT));
			if (!list.contains(businessId)) {
				return activityVO
						.setActivityId(0L)
						.setStatus(1)
						.setPtProportion(ptProportionRatio)
						.setBusinessProportion(businessProportion);
			}
		}
		return activityVO
				.setStatus(0)
				.setPtProportion(0)
				.setBusinessProportion(0);
	}
}
