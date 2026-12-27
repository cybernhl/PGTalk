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

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springblade.im.finance.entity.ConsumerRefundRecord;
import org.springblade.im.finance.vo.ConsumerRefundRecordVO;

import java.util.List;
import java.util.Map;

/**
 * 消费退款记录 Mapper 接口
 *
 * @author BladeX
 * @since 2021-03-22
 */
public interface ConsumerRefundRecordMapper extends BaseMapper<ConsumerRefundRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param consumerRefundRecord
	 * @return
	 */
	List<ConsumerRefundRecordVO> selectConsumerRefundRecordPage(IPage page, ConsumerRefundRecordVO consumerRefundRecord);

	@Select("SELECT crr.id,crr.user_id AS userId,u.nickName,crr.refund_money,crr.merchant_refund_money,crr.order_money,crr.pay_type AS payType,crr.refund_status AS refundStatus,crr.refund_desc AS refundDesc,crr.create_time AS createTime FROM im_consumer_refund_record AS crr LEFT JOIN im_user AS u ON crr.user_id = u.id WHERE crr.business_id = #{userId} ORDER BY crr.create_time DESC")
	List<Map<String,Object>> getConsumerRefundRecordList(@Param("userId") Long userId, IPage<Map<String, Object>> page);

}
