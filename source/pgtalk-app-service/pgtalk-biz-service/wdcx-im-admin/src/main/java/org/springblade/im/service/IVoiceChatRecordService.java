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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springblade.im.live.dto.VoiceChatRecordSearchDTO;
import org.springblade.im.live.entity.VoiceChatRecord;
import org.springblade.im.live.vo.VoiceChatRecordVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.model.excel.VoiceChatRecordExcelVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 声聊记录 服务类
 *
 * @author BladeX
 * @since 2021-03-23
 */
public interface IVoiceChatRecordService extends IService<VoiceChatRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param voiceChatRecord
	 * @return
	 */
	IPage<VoiceChatRecordVO> selectVoiceChatRecordPage(IPage<VoiceChatRecordVO> page, VoiceChatRecordSearchDTO voiceChatRecord);

    QueryWrapper<VoiceChatRecordSearchDTO> getQueryWrapper(VoiceChatRecordSearchDTO voiceChatRecord);

    void updateYesterdayIncome();

    IPage<VoiceChatRecordVO> getAgentVoiceChatRecord(IPage<VoiceChatRecordVO> page, VoiceChatRecordSearchDTO voiceChatRecord);

	List<VoiceChatRecordExcelVo> exportVoiceChatAgentRecord(VoiceChatRecordSearchDTO voiceChatRecord);

	List<VoiceChatRecordExcelVo> exportVoiceChatRecord(VoiceChatRecordSearchDTO voiceChatRecord);

	List<Map<String, Object>> getAgentVoiceChatUserConsumptionList(List<Long> anchorList, String startTime, String endTime);

	BigDecimal countAgentVoiceChatUserConsumption(List<Long> anchorList, String startTime, String endTime);

	BigDecimal countAgentVoiceChatUserConsumption(Long anchorId, String startTime, String endTime);

	boolean updateWithdrawStatus(List<Long> anchorList, String startTime, String endTime);

	boolean updateWithdrawStatus(Long anchorId, String startTime, String endTime);
}
