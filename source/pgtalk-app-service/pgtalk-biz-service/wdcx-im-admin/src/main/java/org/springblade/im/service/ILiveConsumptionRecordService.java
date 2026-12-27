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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.live.entity.LiveConsumptionRecord;
import org.springblade.im.live.vo.LiveConsumptionRecordVO;
import org.springblade.im.model.excel.LiveConsumptionRecordExcelVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 直播消费记录 服务类
 *
 * @author BladeX
 * @since 2021-01-18
 */
public interface ILiveConsumptionRecordService extends IService<LiveConsumptionRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveConsumptionRecord
	 * @return
	 */
	IPage<LiveConsumptionRecordVO> selectLiveConsumptionRecordPage(IPage<LiveConsumptionRecordVO> page, LiveConsumptionRecordVO liveConsumptionRecord);

    List<LiveConsumptionRecordExcelVo> exportLiveConsumptionRecord(Map<String, Object> liveConsumptionRecord);

    List<LiveConsumptionRecordExcelVo> exportAgentLiveConsumptionRecord(Map<String, Object> liveConsumptionRecord);

    List<Map<String, Object>> getAgentAnchorUserDiamondConsumptionList(List<Long> anchorList, String startTime, String endTime);

	BigDecimal countAgentAnchorUserDiamondConsumption(List<Long> anchorList, String startTime, String endTime);

	BigDecimal countAgentAnchorUserDiamondConsumption(Long anchorId, String startTime, String endTime);

	boolean updateWithdrawStatus(List<Long> anchorList, String startTime, String endTime);

	boolean updateWithdrawStatus(Long anchorId, String startTime, String endTime);
}
