package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.service.ConsumerPresentationRecordService;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.activity.entity.ConsumerPresentationRecord;
import org.springblade.im.mapper.ConsumerPresentationRecordMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Service
public class ConsumerPresentationRecordServiceImpl extends ServiceImpl<ConsumerPresentationRecordMapper, ConsumerPresentationRecord> implements ConsumerPresentationRecordService {

	/**
	 * 保存消費贈送記錄
	 *
	 * @return
	 */
	@Override
	public Long saveConsumerPresentationRecord(Long userId, Long destId, BigDecimal money, Long activityId, Integer activityType, Integer giftType,
											   BigDecimal giftAmount, Integer gradeType, BigDecimal companyBearMoney, BigDecimal merchantBearMoney,Integer count) {
		ConsumerPresentationRecord record = new ConsumerPresentationRecord();
		record.setUserId(userId);
		record.setDestId(destId);
		record.setActivityId(activityId);
		record.setConsumerAmount(money);
		record.setActivityType(activityType);
		record.setGiftType(giftType);
		record.setGiftAmount(giftAmount);
		record.setGradeType(gradeType);
		record.setCompanyBearMoney(companyBearMoney);
		record.setMerchantBearMoney(merchantBearMoney);
		record.setCount(count);
		record.setCreateTime(DateUtil.now());
		record.setUpdateTime(DateUtil.now());
		this.save(record);
		return record.getId();
	}

	/**
	 * 獲取用戶的贈送記錄
	 *
	 * @param userId
	 * @param activityId
	 * @return
	 */
	@Override
	public Integer getConsumerPresentationRecordList(Long userId, Long activityId, Long destId) {
		return baseMapper.selectConsumerPresentationRecordList(userId,activityId,destId);
	}

	/**
	 * 活動時間内的消費記錄
	 *
	 * @return
	 */
	@Override
	public Integer getConsumerPresentationRecordList(Long userId, Long destId, Date startTime, Date endTime, Long activityId) {
		return baseMapper.selectPresentationRecordList(userId,destId,startTime,endTime,activityId);
	}
}
