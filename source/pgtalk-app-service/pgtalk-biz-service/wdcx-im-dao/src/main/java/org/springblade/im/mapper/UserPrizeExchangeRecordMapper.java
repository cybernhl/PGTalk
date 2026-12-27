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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.UserPrizeExchangeRecord;
import org.springblade.im.excel.UserPrizeExchangeRecordExcelVo;
import org.springblade.im.activity.vo.UserPrizeExchangeRecordVO;

import java.util.List;
import java.util.Map;

/**
 * 用户奖品兌換记录 Mapper 接口
 *
 * @author BladeX
 * @since 2020-05-09
 */
public interface UserPrizeExchangeRecordMapper extends BaseMapper<UserPrizeExchangeRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param userPrizeExchangeRecord
	 * @return
	 */
	List<UserPrizeExchangeRecordVO> selectUserPrizeExchangeRecordPage(IPage page, UserPrizeExchangeRecordVO userPrizeExchangeRecord);

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<UserPrizeExchangeRecordVO> getExchangeRecord(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<UserPrizeExchangeRecord> wrapper);

	/**
	 * 導出
	 * @param queryWrapper
	 * @return
	 */
    List<UserPrizeExchangeRecordExcelVo> exportUserPrizeExchangeRecord(@Param(Constants.WRAPPER) Wrapper<UserPrizeExchangeRecord> queryWrapper);

	List<Map<String, Object>> selectRecordList(@Param("userId") Long userId, @Param("status") Integer status, Page<?> page);

}
