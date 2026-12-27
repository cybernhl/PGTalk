package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.vo.ComplaintDiscountVO;
import org.springblade.finance.service.ConsumerDiscountActivityConditionService;
import org.springblade.finance.service.ConsumerDiscountActivityService;
import org.springblade.finance.service.ConsumerTransferRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.entity.ConsumerDiscountActivity;
import org.springblade.im.finance.entity.ConsumerDiscountActivityCondition;
import org.springblade.im.mapper.ConsumerDiscountActivityMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 消费优惠活动 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-29
 */
@Service
public class ConsumerDiscountActivityServiceImpl extends ServiceImpl<ConsumerDiscountActivityMapper, ConsumerDiscountActivity> implements ConsumerDiscountActivityService {

    @Autowired
    private ConsumerTransferRecordService consumerTransferRecordService;

    @Autowired
    private ConsumerDiscountActivityConditionService consumerDiscountActivityConditionService;

    @Override
    public List<ConsumerDiscountActivity> getConsumerDiscountActivity(Long merchantId) {
		Date now = DateUtils.now();
		return this.lambdaQuery()
			.eq(ConsumerDiscountActivity::getStatus, IsEnable.enabled.getCode())
			.le(ConsumerDiscountActivity::getStartTime, now)
			.ge(ConsumerDiscountActivity::getEndTime, now)
			.apply(Func.isNotEmpty(merchantId), "FIND_IN_SET({0},participant)", merchantId)
			.list();

    }

    @Override
    public List<ConsumerDiscountActivity> getConsumerDiscountActivity() {
		return getConsumerDiscountActivity(null);
    }

	@Override
	public DiscountActivityPayBO getDiscountBearMoney(Long userId, Long merchantId, BigDecimal amount, boolean isRecommend) {
		DiscountActivityPayBO discountActivityPayBO = new DiscountActivityPayBO().setAmount(amount).setUserPayAfterDiscount(amount).setMerchantMoneyAfterDiscount(amount);
		List<ConsumerDiscountActivity> activityList = getConsumerDiscountActivity(merchantId);
		if (activityList.size() == 0) {
			return discountActivityPayBO;
		}
		ConsumerDiscountActivity activity = activityList.get(0);
		boolean checkCondition;
		if (isRecommend) {
			boolean recommendDiscount = recommendDiscount(userId, merchantId, activity);
			if (!recommendDiscount) {
				checkCondition = noRecommendDiscount(userId, merchantId,  activity);
				if (checkCondition) {
					isRecommend = false;
				}
			} else {
				checkCondition = true;
			}
		} else {
			checkCondition = noRecommendDiscount(userId, merchantId,  activity);
		}
		if (!checkCondition) {
			return discountActivityPayBO;
		}
		Integer targetType = isRecommend ? 0 : 1;
		List<ConsumerDiscountActivityCondition> discountCondition;
		Integer discountBearLimit;
		if (isRecommend) {
			discountCondition = consumerDiscountActivityConditionService.getDiscountCondition(activity.getId(), targetType, activity.getRecommendDiscountType(), amount);
			discountBearLimit = activity.getRecommendDiscountBearLimit();
		} else {
			discountCondition = consumerDiscountActivityConditionService.getDiscountCondition(activity.getId(), targetType, activity.getNoRecommendDiscountType(), amount);
			discountBearLimit = activity.getNoRecommendDiscountBearLimit();
		}
		if (discountCondition.size() == 0) {
			return discountActivityPayBO;
		}
		ConsumerDiscountActivityCondition complaintDiscountActivityCondition = discountCondition.get(0);
		if (amount.compareTo(complaintDiscountActivityCondition.getComplaintLimit()) >= 0) {
			BigDecimal bearLimit = MoneyFormatUtils.div8(new BigDecimal(discountBearLimit.toString()), new BigDecimal("100"));
			// 0 满减 1 折扣
			BigDecimal realMoney = BigDecimal.ZERO;
			BigDecimal discount = BigDecimal.ZERO;
			if (complaintDiscountActivityCondition.getDiscountType() == 0) {
				discount = MoneyFormatUtils.moneyFormatToBigDecimal(complaintDiscountActivityCondition.getDiscount(), 0, BigDecimal.ROUND_HALF_UP);
				realMoney = MoneyFormatUtils.sub(amount, discount, MoneyFormatUtils.DEF_DIV_SCALE);
			}
			if (complaintDiscountActivityCondition.getDiscountType() == 1) {
				BigDecimal discountScale = MoneyFormatUtils.div8(complaintDiscountActivityCondition.getDiscount(), new BigDecimal("100"));
				realMoney = MoneyFormatUtils.mul(discountScale, amount, 0, BigDecimal.ROUND_HALF_UP);
				discount = MoneyFormatUtils.sub(amount, realMoney, MoneyFormatUtils.DEF_DIV_SCALE);
			}
			BigDecimal companyBearMoney = MoneyFormatUtils.mul(discount, bearLimit, 0, BigDecimal.ROUND_HALF_UP);
			BigDecimal merchantBearMoney = MoneyFormatUtils.sub(discount, companyBearMoney, MoneyFormatUtils.DEF_DIV_SCALE);

			discountActivityPayBO.setDiscountMoney(discount).setUserPayAfterDiscount(realMoney).setCompanyBearMoney(companyBearMoney).setMerchantBearMoney(merchantBearMoney);

			if (bearLimit.compareTo(BigDecimal.ZERO) <= 0) {
				discountActivityPayBO.setMerchantMoneyAfterDiscount(realMoney);
			} else {
				discountActivityPayBO.setMerchantMoneyAfterDiscount(MoneyFormatUtils.add(realMoney, companyBearMoney, 0, BigDecimal.ROUND_HALF_UP));
			}
			return discountActivityPayBO.setMerchantDiscountId(activity.getId());
		}
		return discountActivityPayBO;
	}

    /**
     * 获取优惠金额
     * @param userId
     * @param merchantId
     * @param amount
     * @param isRecommend
     * @return
     */
    @Override
    public BigDecimal getDiscountMoney(Long userId, Long merchantId, BigDecimal amount, boolean isRecommend) {
        List<ConsumerDiscountActivity> activityList = getConsumerDiscountActivity(merchantId);
        if (activityList.size() == 0) {
            return amount;
        }
        ConsumerDiscountActivity activity = activityList.get(0);
        boolean checkCondition;
        if (isRecommend) {
            boolean recommendDiscount = recommendDiscount(userId, merchantId, activity);
            if (!recommendDiscount) {
                checkCondition = noRecommendDiscount(userId, merchantId,  activity);
                if (checkCondition) {
                    isRecommend = false;
                }
            } else {
                checkCondition = true;
            }
        } else {
            checkCondition = noRecommendDiscount(userId, merchantId,  activity);
        }
        if (!checkCondition) {
            return amount;
        }
        Integer targetType = isRecommend ? 0 : 1;
        List<ConsumerDiscountActivityCondition> discountCondition;
        if (isRecommend) {
            discountCondition = consumerDiscountActivityConditionService.getDiscountCondition(activity.getId(), targetType, activity.getRecommendDiscountType(), amount);
        } else {
            discountCondition = consumerDiscountActivityConditionService.getDiscountCondition(activity.getId(), targetType, activity.getNoRecommendDiscountType(), amount);
        }
        if (discountCondition.size() == 0) {
            return amount;
        }
        ConsumerDiscountActivityCondition complaintDiscountActivityCondition = discountCondition.get(0);
        if (amount.compareTo(complaintDiscountActivityCondition.getComplaintLimit()) >= 0) {
            // 0 满减 1 折扣
            if (complaintDiscountActivityCondition.getDiscountType() == 0) {
                BigDecimal discount = MoneyFormatUtils.moneyFormatToBigDecimal(complaintDiscountActivityCondition.getDiscount(), 0, BigDecimal.ROUND_HALF_UP);
                return MoneyFormatUtils.sub(amount, discount, MoneyFormatUtils.DEF_DIV_SCALE);
            }
            if (complaintDiscountActivityCondition.getDiscountType() == 1) {
                BigDecimal discount = MoneyFormatUtils.div8(complaintDiscountActivityCondition.getDiscount(), new BigDecimal("100"));
                return MoneyFormatUtils.mul(discount, amount, 0, BigDecimal.ROUND_HALF_UP);
            }
        }
        return amount;
    }

    /**
     * 校验条件
     * @param userId
     * @param destId
     * @param startTime
     * @param endTime
     * @param condition
     * @return
     */
    private boolean checkCondition(Long userId, Long destId, LocalDateTime startTime, LocalDateTime endTime, Integer condition) {
        Long count;
        switch (condition) {
            case 0:
                count = consumerTransferRecordService.getConsumerTransfer(userId, destId, startTime, endTime);
                if (count > 0) {
                    return false;
                }
                return true;
            case 1:
                Date now = DateUtils.now();
                ImUser user = PGTalkUserCache.getImUser(userId);
                Date registerTime = new Date(user.getCreateTime());
                if (!DateUtils.isSameDay(registerTime, now)) {
                    return false;
                }
                boolean effectiveDate = DateUtils.isEffectiveDate(registerTime, Date.from( startTime.atZone( ZoneId.systemDefault()).toInstant()), Date.from( endTime.atZone( ZoneId.systemDefault()).toInstant()));
                if (!effectiveDate) {
                    return false;
                }
                count = consumerTransferRecordService.getConsumerTransfer(userId, destId, startTime, endTime);
                if (count > 0) {
                    return false;
                }
                return true;
            case 2:
                return true;
        }
        return false;
    }

    /**
     * 计算折扣
     *
     * @author Tyd
     * @date 2020-12-09 17:40
     */
    @Override
    public Result<ComplaintDiscountVO> calculateDiscount(Long userId, Long destId, Integer type) {
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        ComplaintDiscountVO discountVO = new ComplaintDiscountVO();
        discountVO.setCheckCondition(false);
        if (destId == 0) {
            return Result.createSuccessData(discountVO);
        }
        Long sourceUserId;
        ImUser destUser;
        // 0 收款 1 付款
        if (type == 0) {
            // 自己是收款方
            sourceUserId = userId;
            // 对方是付款方
            destUser = PGTalkUserCache.getImUser(destId);
        } else {
            // 对方是付款方
            sourceUserId = destId;
            // 我是收款方
            destUser = user;
        }
        if (sourceUserId == 0 || Func.isEmpty(destUser.getId())) {
            return Result.createSuccessData(discountVO);
        }
        List<ConsumerDiscountActivity> activityList = getConsumerDiscountActivity(sourceUserId);
        if (activityList.size() == 0) {
            return Result.createSuccessData(discountVO);
        }
        boolean isRecommend;
        if (Objects.nonNull(destUser.getRecommandUserId()) && destUser.getRecommandUserId().equals(sourceUserId)) {
            isRecommend = true;
        } else {
            isRecommend = false;
        }
        boolean checkCondition;
        ConsumerDiscountActivity activity = activityList.get(0);
        if (isRecommend) {
            boolean recommendDiscount = recommendDiscount(destUser.getId(), sourceUserId, activity);
            if (!recommendDiscount) {
                checkCondition = noRecommendDiscount(destUser.getId(), sourceUserId, activity);
                if (checkCondition) {
                    isRecommend = false;
                }
            } else {
                checkCondition = true;
            }
        } else {
            checkCondition = noRecommendDiscount(destUser.getId(), sourceUserId, activity);
        }
        if (!checkCondition) {
            return Result.createSuccessData(discountVO);
        }
        Integer targetType = isRecommend ? 0 : 1;
        List<ConsumerDiscountActivityCondition> discountCondition;
        if (isRecommend) {
            discountCondition = consumerDiscountActivityConditionService.getDiscountCondition(activity.getId(), targetType, activity.getRecommendDiscountType());
        } else {
            discountCondition = consumerDiscountActivityConditionService.getDiscountCondition(activity.getId(), targetType, activity.getNoRecommendDiscountType());
        }
        if (discountCondition.size() == 0) {
            return Result.createSuccessData(discountVO);
        }
        ConsumerDiscountActivityCondition complaintDiscountActivityCondition = discountCondition.get(0);
        discountVO.setCheckCondition(true);
        discountVO.setDiscountType(complaintDiscountActivityCondition.getDiscountType());
        discountVO.setComplaintLimit(MoneyFormatUtils.toString(complaintDiscountActivityCondition.getComplaintLimit()));
        discountVO.setDiscount(MoneyFormatUtils.toString(complaintDiscountActivityCondition.getDiscount()));
        return Result.createSuccessData(discountVO);
    }

    /**
     * 推荐优惠
     * @param sourceUserId
     * @param userId
     * @param activity
     * @return
     */
    public boolean recommendDiscount(Long userId, Long sourceUserId, ConsumerDiscountActivity activity) {
        Integer condition = activity.getRecommendDiscountCondition();
        return checkCondition(userId, sourceUserId, DateUtil.fromDate(activity.getStartTime()), DateUtil.fromDate(activity.getEndTime()), condition);
    }

    /**
     * 非推荐优惠
     * @param sourceUserId
     * @param userId
     * @param activity
     * @return
     */
    public boolean noRecommendDiscount(Long userId, Long sourceUserId, ConsumerDiscountActivity activity) {
        Integer condition = activity.getNoRecommendDiscountCondition();
        return checkCondition(userId, sourceUserId, DateUtil.fromDate(activity.getStartTime()), DateUtil.fromDate(activity.getEndTime()), condition);
    }

	@Override
	public List<Long> getAllParticipant(String ids) {
		return Func.toLongList(baseMapper.getAllParticipant(Func.toLongList(ids)));
	}
}
