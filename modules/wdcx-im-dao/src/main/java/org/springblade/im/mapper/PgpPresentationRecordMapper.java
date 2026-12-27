package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.Activity;
import org.springblade.im.activity.entity.PgpPresentationRecord;
import org.springblade.im.activity.vo.ActivityVO;
import org.springblade.im.activity.vo.PgpPresentationRecordVO;

import java.util.List;

public interface PgpPresentationRecordMapper extends BaseMapper<PgpPresentationRecord> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param
	 * @return
	 */
	List<PgpPresentationRecordVO> selectPgpPresentationRecordPage(IPage page, PgpPresentationRecordVO presentationRecordVO);

	List<PgpPresentationRecord> selectPgpPresentationRecordList(@Param("userId") Long userId,@Param("activityId") Long activityId);

}
