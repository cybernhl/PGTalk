/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.mapper;

import org.springblade.im.activity.entity.GameActivityRecord;
import org.springblade.im.activity.vo.GameActivityRecordVO;
import org.springblade.im.excel.GameActivityRecordExcelVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import java.util.List;

/**
 * 遊戲活动抽奖记录 Mapper 接口
 *
 * @author BladeX
 * @since 2022-11-01
 */
public interface GameActivityRecordMapper extends BaseMapper<GameActivityRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param gameActivityRecord
	 * @return
	 */
	List<GameActivityRecordVO> selectGameActivityRecordPage(IPage page, GameActivityRecordVO gameActivityRecord);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<GameActivityRecordExcelVo> exportGameActivityRecord(@Param(Constants.WRAPPER) Wrapper<GameActivityRecord> wrapper);

}
