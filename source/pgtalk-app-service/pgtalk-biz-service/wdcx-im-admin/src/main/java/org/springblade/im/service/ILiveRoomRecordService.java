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
package org.springblade.im.service;

import org.springblade.common.model.MongoPage;
import org.springblade.core.tool.api.R;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.dto.LiveMessageSearchDTO;
import org.springblade.im.model.excel.LiveMessageExcelVo;
import org.springblade.im.model.excel.LiveRoomRecordExcelVo;
import org.springblade.im.live.vo.LiveRoomRecordVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;
import java.util.Map;

/**
 * 直播记录 服务类
 *
 * @author BladeX
 * @since 2021-01-22
 */
public interface ILiveRoomRecordService extends IService<LiveRoomRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveRoomRecord
	 * @return
	 */
	IPage<LiveRoomRecordVO> selectLiveRoomRecordPage(IPage<LiveRoomRecordVO> page, Map<String,Object> liveRoomRecord);

	LiveRoomRecord getLastLiveRoomRecord (Long liveId);

    IPage<LiveRoomRecordVO> getAgentLiveRoomRecord(IPage<LiveRoomRecordVO> page, Map<String, Object> liveRoomRecord);

	List<LiveRoomRecordExcelVo> exportAgentLiveRoomRecord(Map<String, Object> liveRoomRecord);

	List<LiveRoomRecordExcelVo> exportLiveRoomRecord(Map<String, Object> liveRoomRecord);

	R<MongoPage> getLiveMessage(LiveMessageSearchDTO dto);

	void pullLiveMessage(Integer isFinish);

	List<LiveMessageExcelVo> exportLiveMessage(LiveMessageSearchDTO dto);

	Double countValidDuration(Map<String, Object> liveRoomRecord);
}
