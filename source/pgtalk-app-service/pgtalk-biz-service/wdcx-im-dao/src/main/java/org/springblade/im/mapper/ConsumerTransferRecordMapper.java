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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springblade.im.excel.ConsumerTransferReportExcelVO;
import org.springblade.im.finance.entity.ConsumerTransferRecord;
import org.springblade.im.finance.vo.ConsumerTransferRecordVO;
import org.springblade.im.finance.vo.ConsumerTransferReportVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 消费转账记录 Mapper 接口
 *
 * @author BladeX
 * @since 2021-03-22
 */
public interface ConsumerTransferRecordMapper extends BaseMapper<ConsumerTransferRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param consumerTransferRecord
	 * @return
	 */
	List<ConsumerTransferRecordVO> selectConsumerTransferRecordPage(IPage page, ConsumerTransferRecordVO consumerTransferRecord);

	Long selectConsumerTransfer(@Param("userId") Long userId, @Param("destId") Long destId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

	@Select("SELECT ctr.*, u.nickName FROM im_consumer_transfer_record AS ctr INNER JOIN im_user AS u ON ctr.user_id = u.id WHERE ctr.dest_id = #{userId} order by create_time desc")
	List<ConsumerTransferRecordVO> getConsumerTransferRecordList(@Param("userId") Long userId, IPage<ConsumerTransferRecordVO> page);

	List<ConsumerTransferReportVO> selectConsumerTransferReportPage(IPage page, @Param(Constants.WRAPPER) Wrapper<ConsumerTransferReportVO> wrapper);

	List<ConsumerTransferReportExcelVO> exportConsumerTransferReport(@Param(Constants.WRAPPER) Wrapper<ConsumerTransferReportVO> wrapper);

    BigDecimal selectCountAgentBusinessUserConsumption(@Param(Constants.WRAPPER) Wrapper<ConsumerTransferRecord> wrapper);

	Integer selectConsumerPresentation(@Param("userId") Long userId, @Param("destId") Long destId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}
