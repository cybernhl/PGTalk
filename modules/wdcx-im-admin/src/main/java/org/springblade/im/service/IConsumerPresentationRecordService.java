package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.ConsumerPresentationRecord;
import org.springblade.im.activity.vo.ConsumerPresentationRecordVO;

/**
 * 消費活動記錄表
 */
public interface IConsumerPresentationRecordService extends IService<ConsumerPresentationRecord> {
	/**
	 * 自定義分頁
	 */
	IPage<ConsumerPresentationRecordVO> selectConsumerPresentationRecordPage(IPage<ConsumerPresentationRecordVO> page, ConsumerPresentationRecordVO consumerPresentationRecordVO);
}
