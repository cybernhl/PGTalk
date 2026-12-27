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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.entity.UserPrizeExchangeRecord;
import org.springblade.im.excel.UserPrizeExchangeRecordExcelVo;
import org.springblade.im.activity.vo.UserPrizeExchangeRecordVO;

import java.util.List;

/**
 * 用户奖品兌換记录 服务类
 *
 * @author BladeX
 * @since 2020-05-09
 */
public interface IUserPrizeExchangeRecordService extends IService<UserPrizeExchangeRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param userPrizeExchangeRecord
	 * @return
	 */
	IPage<UserPrizeExchangeRecordVO> selectUserPrizeExchangeRecordPage(IPage<UserPrizeExchangeRecordVO> page, UserPrizeExchangeRecordVO userPrizeExchangeRecord);

	/**
	 * 審核兌換
	 * @param userPrizeExchangeRecord
	 * @return
	 */
	R auditExchange(UserPrizeExchangeRecord userPrizeExchangeRecord);

	/**
	 * 導出
	 * @param queryWrapper
	 * @return
	 */
	List<UserPrizeExchangeRecordExcelVo> exportUserPrizeExchangeRecord(Wrapper<UserPrizeExchangeRecord> queryWrapper);

	/**
	 * 根据状态获取记录
	 *
	 * @param status
	 * @return
	 */
	List<UserPrizeExchangeRecord> getUserPrizeExchangeRecordList(Integer status);
}
