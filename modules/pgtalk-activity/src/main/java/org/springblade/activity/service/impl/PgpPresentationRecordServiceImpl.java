package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.service.PgpPresentationRecordService;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.activity.entity.PgpPresentationRecord;
import org.springblade.im.mapper.PgpPresentationRecordMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PgpPresentationRecordServiceImpl extends ServiceImpl<PgpPresentationRecordMapper, PgpPresentationRecord> implements PgpPresentationRecordService {


	/**
	 * 獲取用戶的贈送記錄
	 *
	 * @param userId
	 * @return
	 */
	@Override
	public List<PgpPresentationRecord> getPgpPresentationRecordList(Long userId,Long activityId) {
		return baseMapper.selectPgpPresentationRecordList(userId,activityId);
	}

	/**
	 * 獲取數據庫數據數量
	 *
	 * @param uerId
	 * @return
	 */
	@Override
	public boolean getPresentationRecord(Long uerId, Long activityId, Integer rechargeMode) {
		return this.lambdaQuery()
			.eq(PgpPresentationRecord::getUserId, uerId)
			.eq(PgpPresentationRecord::getRechargeMode, rechargeMode)
			.eq(PgpPresentationRecord::getActivityId, activityId).last("Limit 1").count() > 0;
	}

	/**
	 * 保存贈送記錄
	 * @param userId
	 * @param activityId
	 * @param activityType   活動類型：首次/滿額
	 * @param giftType		貨幣類型 PGP/PT
	 * @param money
	 * @param giftAmount	贈送金額
	 * @param gradeType		分級
	 * @return
	 */
	@Override
	public Long saveActivityRecord(Long userId, Long activityId,Integer activityType,Integer giftType,BigDecimal money,BigDecimal giftAmount,Integer gradeType, Integer rechargeMode) {
		PgpPresentationRecord presentationRecord = new PgpPresentationRecord();
		presentationRecord.setUserId(userId);
		presentationRecord.setActivityId(activityId);
		presentationRecord.setPurchaseAmount(money);
		presentationRecord.setActivityType(activityType);
		presentationRecord.setGiftAmount(giftAmount);
		presentationRecord.setGiftType(giftType);
		presentationRecord.setGradeType(gradeType);
		presentationRecord.setRechargeMode(rechargeMode);
		presentationRecord.setCreateTime(DateUtil.now());
		presentationRecord.setUpdateTime(DateUtil.now());
		this.save(presentationRecord);
		return presentationRecord.getId();
	}
}
