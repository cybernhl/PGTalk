package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.ConsumerPresentationRecord;
import org.springblade.im.activity.entity.PgpPresentationRecord;

import javax.xml.crypto.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 消費贈送記錄 實體類
 *
 */
public interface ConsumerPresentationRecordService  extends IService<ConsumerPresentationRecord> {

	/**
	 * 保存消費贈送記錄
	 *
	 * @return
	 */
	Long saveConsumerPresentationRecord(Long userId, Long destId, BigDecimal money,Long activityId,Integer activityType,Integer giftType,
										BigDecimal giftAmount,Integer gradeType,BigDecimal companyBearMoney,BigDecimal merchantBearMoney,Integer count);


	/**
	 * 獲取用戶的贈送記錄
	 *
	 * @return
	 */
	Integer getConsumerPresentationRecordList(Long userId, Long activityId, Long destId);

	/**
	 *活動時間内的消費記錄
	 * @return
	 */
	Integer getConsumerPresentationRecordList(Long userId, Long destId, Date startTime, Date endTime, Long activityId);
}
