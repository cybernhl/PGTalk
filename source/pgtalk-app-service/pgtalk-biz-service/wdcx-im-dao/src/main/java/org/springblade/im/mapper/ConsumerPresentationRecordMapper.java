package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.ConsumerPresentationRecord;
import org.springblade.im.activity.vo.ConsumerPresentationRecordVO;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 消費贈送記錄
 *
 */
public interface ConsumerPresentationRecordMapper extends BaseMapper<ConsumerPresentationRecord> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @return
	 */
	List<ConsumerPresentationRecordVO> selectConsumerPresentationRecordPage(IPage page, ConsumerPresentationRecordVO presentationRecordVO);

	Integer selectConsumerPresentationRecordList(Long userId, Long activityId,Long merchantStr);

	Integer selectPresentationRecordList(@Param("userId") Long userId, @Param("destId") Long destId, @Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("activityId") Long activityId);
}
