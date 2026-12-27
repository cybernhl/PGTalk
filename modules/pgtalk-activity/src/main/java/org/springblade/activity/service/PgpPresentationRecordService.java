package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.PgpPresentationRecord;

import java.math.BigDecimal;
import java.util.List;

/**
 * 滿贈PGP活動記錄 實體類
 */
public interface PgpPresentationRecordService extends IService<PgpPresentationRecord> {


	/**
	 * 獲取用戶的贈送記錄
	 *
	 * @return
	 */
	List<PgpPresentationRecord> getPgpPresentationRecordList(Long userId,Long activityId);


	/**
	 * 獲取數據庫數據數量
	 */

	boolean getPresentationRecord(Long uerId, Long activityId, Integer rechargeMode);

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
	Long saveActivityRecord(Long userId, Long activityId,Integer activityType,Integer giftType,BigDecimal money,BigDecimal giftAmount,Integer gradeType, Integer rechargeMode);
}
