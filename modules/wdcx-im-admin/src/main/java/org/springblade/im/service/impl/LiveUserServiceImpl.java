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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.AuditStatus;
import org.springblade.im.common.LiveStatus;
import org.springblade.im.common.UserStatus;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.live.dto.LiveUserDTO;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.live.feign.ILiveClient;
import org.springblade.im.live.vo.LiveUserVO;
import org.springblade.im.mapper.LiveUserMapper;
import org.springblade.im.model.excel.LiveUserExcelVo;
import org.springblade.im.service.ILiveFansService;
import org.springblade.im.service.ILiveRoomService;
import org.springblade.im.service.ILiveUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 主播 服务实现类
 *
 * @author BladeX
 * @since 2021-01-19
 */
@Service
public class LiveUserServiceImpl extends ServiceImpl<LiveUserMapper, LiveUser> implements ILiveUserService {

	@Autowired
	private ILiveRoomService liveRoomService;
	@Autowired
	private ILiveFansService liveFansService;
	@Autowired
	private ILiveClient liveClient;

	@Transactional
	@Override
	public boolean auditLiveUser(LiveUser liveUser) {
		liveUser.setAuditTime(LocalDateTime.now());
		liveUser.setOperator(AuthUtil.getUserName());
		if (Func.isEmpty(liveUser.getAgentId())) {
			liveUser.setAgentId(0L);
		}
		boolean success = updateById(liveUser);
		if (liveUser.getAuditStatus() == AuditStatus.SUCCESS.getCode()) {
			LiveRoom liveRoom = new LiveRoom();
			liveRoom.setUserId(liveUser.getUserId());
			liveRoom = liveRoomService.getOne(new QueryWrapper<>(liveRoom));
			if (liveRoom == null) {
				liveRoom = new LiveRoom();
				liveRoom.setUserStatus(1);
				liveRoom.setUserId(liveUser.getUserId());
				liveRoom.setUserName(liveUser.getUserName());
				liveRoom.setCreateTime(LocalDateTime.now());
				liveRoom.setUpdateTime(LocalDateTime.now());
				success = liveRoomService.save(liveRoom);
			}
			liveClient.sendLiveAuditNotice(liveRoom.getUserId(), AuditStatus.SUCCESS.getCode(), "", IMConstants.MSG_TYPE_LIVE_AUDIT_ERROR);
		} else if (liveUser.getAuditStatus() == AuditStatus.ERROR.getCode()) {
			liveClient.sendLiveAuditNotice(liveUser.getUserId(), AuditStatus.ERROR.getCode(), liveUser.getRemark(), IMConstants.MSG_TYPE_LIVE_AUDIT_ERROR);
		}
		return success;
	}

	@Override
	public LiveUserVO getDetail(LiveUserDTO liveUserDTO) {
		List<LiveUserVO> liveUserList = baseMapper.selectAuthorList(null, liveUserDTO);
		if (liveUserList != null && liveUserList.size() > 0) {
			return liveUserList.get(0);
		}
		return null;
	}

	@Override
	public IPage<LiveUserVO> getAuthorList(IPage<LiveUserDTO> page, LiveUserDTO liveUserDTO) {
		List<LiveUserVO> liveUserList = baseMapper.selectAuthorList(page, liveUserDTO);

		List<Long> userIdList = new ArrayList<>();
		for (LiveUserVO liveUserVO : liveUserList) {
			userIdList.add(liveUserVO.getUserId());
		}

		Map<Long, Integer> fansCountMap = new HashMap<>();
		List<Map<String, Object>> list = liveFansService.selectUserLiveFansCount(userIdList);
		for (Map<String, Object> map : list) {
			Long userId = Long.parseLong(map.get("userId").toString());
			Integer count = Integer.parseInt(map.get("fansCount").toString());
			fansCountMap.put(userId, count);
		}
		for (LiveUserVO liveUserVO : liveUserList) {
			Integer fansCount = fansCountMap.get(liveUserVO.getUserId());
			fansCount = fansCount == null ? 0 : fansCount;
			liveUserVO.setFansCount(fansCount);
		}
		IPage<LiveUserVO> liveUserPage = new Page<>(page.getCurrent(), page.getCurrent());
		liveUserPage.setTotal(page.getTotal());
		liveUserPage.setRecords(liveUserList);
		return liveUserPage;
	}

	@Override
	public IPage<LiveUser> getLiveUserList(IPage<LiveUser> page, LiveUserDTO liveUser) {
		List<LiveUser> liveUsers = baseMapper.selectLiveUserList(page, liveUser);
		page.setRecords(liveUsers);
		return page;
	}

	@Override
	public LiveUser getLiveUserOne(LiveUserDTO liveUser) {
		List<LiveUser> liveUsers = baseMapper.selectLiveUserList(null, liveUser);
		if (liveUsers != null && liveUsers.size() > 0) {
			return liveUsers.get(0);
		}
		return null;
	}

	@Override
	@Transactional
	public boolean saveLiveUser(LiveUser liveUser) {
		LiveUser user = this.lambdaQuery().eq(LiveUser::getUserId, liveUser.getUserId()).one();
		if (Func.isNotEmpty(user)) {
			return false;
		}
		liveUser.setAuditTime(LocalDateTime.now());
		liveUser.setOperator(AuthUtil.getNickName());
		liveUser.setCreateTime(LocalDateTime.now());
		liveUser.setAuditStatus(AuditStatus.SUCCESS.getCode());
		boolean success = save(liveUser);
		LiveRoom liveRoom = new LiveRoom();
		liveRoom.setUserId(liveUser.getUserId());
		liveRoom = liveRoomService.getOne(new QueryWrapper<>(liveRoom));
		if (liveRoom == null) {
			liveRoom = new LiveRoom();
			liveRoom.setUserStatus(1);
			liveRoom.setUserId(liveUser.getUserId());
			liveRoom.setUserName(liveUser.getUserName());
			liveRoom.setCreateTime(LocalDateTime.now());
			liveRoom.setUpdateTime(LocalDateTime.now());
			success = liveRoomService.save(liveRoom);
			liveClient.sendLiveAuditNotice(liveRoom.getUserId(), AuditStatus.SUCCESS.getCode(), "", IMConstants.MSG_TYPE_LIVE_AUDIT_ERROR);
		}
		return success;
	}

	@Override
	public IPage<LiveUserVO> getAgentAuthorList(IPage<LiveUserVO> page, LiveUserDTO liveUserDTO) {
		QueryWrapper<LiveUserDTO> queryWrapper = getLiveUserQueryWrapper(liveUserDTO);
		return page.setRecords(baseMapper.selectLiveAgentUserList(page, queryWrapper, liveUserDTO.getIncomeBegTime(), liveUserDTO.getIncomeEndTime()));
	}

	@Override
	public List<LiveUserExcelVo> exportAuthorList(LiveUserDTO liveUserDTO) {
		QueryWrapper<LiveUserDTO> queryWrapper = getLiveUserQueryWrapper(liveUserDTO);
		List<LiveUserVO> list = baseMapper.selectLiveAgentUserList(queryWrapper, liveUserDTO.getIncomeBegTime(), liveUserDTO.getIncomeEndTime());
		List<LiveUserExcelVo> liveUserExcelVoList = new LinkedList<>();
		list.stream().forEach(item -> {
			LiveUserExcelVo liveUserExcelVo = new LiveUserExcelVo();
			BeanUtil.copy(item, liveUserExcelVo);
			liveUserExcelVo.setUserStatus(UserStatus.getEnumByCode(item.getUserStatus()).getDesc());
			liveUserExcelVo.setLiveStatus(LiveStatus.getEnumByCode(item.getLiveStatus()).getDesc());
			liveUserExcelVoList.add(liveUserExcelVo);
		});
		return liveUserExcelVoList;
	}

	private QueryWrapper<LiveUserDTO> getLiveUserQueryWrapper(LiveUserDTO liveUserDTO) {
		QueryWrapper<LiveUserDTO> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.eq("l.agent_id", liveUserDTO.getAgentId())
			.eq("l.audit_status", 1)
			.eq(Func.isNotEmpty(liveUserDTO.getUserId()), "l.user_id", liveUserDTO.getUserId())
			.like(Func.isNotBlank(liveUserDTO.getUserName()), "u.nickName", liveUserDTO.getUserName())
			.like(Func.isNotBlank(liveUserDTO.getTelephone()), "l.telephone", liveUserDTO.getTelephone())
			.eq(Func.isNotEmpty(liveUserDTO.getUserStatus()), "r.user_status", liveUserDTO.getUserStatus())
			.eq(Func.isNotEmpty(liveUserDTO.getLiveStatus()), "r.live_status", liveUserDTO.getLiveStatus())
			.between(Func.isNotEmpty(liveUserDTO.getBegTime()) && Func.isNotEmpty(liveUserDTO.getEndTime()), "l.create_time", liveUserDTO.getBegTime(), liveUserDTO.getEndTime())
		;
		return queryWrapper;
	}

	@Override
	public List<Long> getAgentAnchorList(Long agentId) {
		return this.lambdaQuery().eq(LiveUser::getAgentId, agentId).list().stream().map(LiveUser::getUserId).collect(Collectors.toList());
	}

	@Override
	public List<LiveUser> getNoAgentAnchorList() {
		return this.lambdaQuery()
			.isNull(LiveUser::getAgentId).or().le(LiveUser::getAgentId, 0).list();
	}

	@Override
	public boolean cleanAnchorAgent(Long anentId) {
		return this.lambdaUpdate().eq(LiveUser::getAgentId, anentId).set(LiveUser::getAgentId, 0).update();
	}

	@Override
	public List<LiveUser> getAgentAnchorUserList(Long agentId, Long userId, String nickName) {
		return baseMapper.selectAgentLiveUserList(agentId, userId, nickName);
	}

	/**
	 * 查詢主播詳細資料
	 *
	 */
	@Override
	public LiveUserVO getOneLiveUser(Long anchorId) {
		return baseMapper.selectLiveUserId(anchorId);
	}
}
