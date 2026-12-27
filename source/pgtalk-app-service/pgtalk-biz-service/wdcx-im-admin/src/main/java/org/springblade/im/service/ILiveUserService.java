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
import org.springblade.im.live.dto.LiveUserDTO;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.model.excel.LiveUserExcelVo;
import org.springblade.im.live.vo.LiveUserVO;

import java.util.List;

/**
 * 主播 服务类
 *
 * @author BladeX
 * @since 2021-01-19
 */
public interface ILiveUserService extends IService<LiveUser> {

	/**
	 * 主播审核
	 * @param liveUser
	 * @return
	 */
	boolean auditLiveUser(LiveUser liveUser);

	/**
	 * 主播明细
	 * @param liveUserDTO
	 * @return
	 */
	LiveUserVO getDetail(LiveUserDTO liveUserDTO);

	/**
	 * 播主列表
	 * @return
	 */
	IPage<LiveUserVO> getAuthorList(IPage<LiveUserDTO> page,LiveUserDTO liveUserDTO);

	IPage<LiveUser> getLiveUserList(IPage<LiveUser> page,LiveUserDTO liveUser);

	LiveUser getLiveUserOne(LiveUserDTO liveUser);

	/**
	 * 新增主播
	 */
	boolean saveLiveUser(LiveUser liveUser);

    IPage<LiveUserVO> getAgentAuthorList(IPage<LiveUserVO> page, LiveUserDTO liveUserDTO);

	List<LiveUserExcelVo> exportAuthorList(LiveUserDTO liveUserDTO);

	List<Long> getAgentAnchorList(Long agentId);

	List<LiveUser> getNoAgentAnchorList();

	boolean cleanAnchorAgent(Long anentId);

	List<LiveUser> getAgentAnchorUserList(Long agentId, Long userId, String nickName);

	/**
	 * 查詢主播詳細資料
	 */
	LiveUserVO getOneLiveUser(Long anchorId);
}
