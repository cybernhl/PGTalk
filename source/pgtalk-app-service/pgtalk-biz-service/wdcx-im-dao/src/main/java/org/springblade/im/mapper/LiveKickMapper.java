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
import org.springblade.im.live.entity.LiveKick;
import org.springblade.im.live.vo.LiveKickVO;

import java.util.List;
import java.util.Map;

/**
 * 直播踢人 Mapper 接口
 *
 * @author BladeX
 * @since 2021-01-19
 */
public interface LiveKickMapper extends BaseMapper<LiveKick> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<LiveKickVO> selectLiveKickPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<LiveKick> wrapper);

	@Select("SELECT k.user_id as userId,k.create_time as createTime,u.nickName,u.headUrl FROM im_live_kick AS k LEFT JOIN im_user AS u ON k.user_id = u.id WHERE k.anchor_id = #{anchorId}")
	List<Map<String, Object>> getBlackList(IPage<LiveKick> page, Long anchorId);
}
