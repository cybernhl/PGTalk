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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.UserStatus;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.live.entity.VoiceChatPayTemplate;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.feign.IVoiceClient;
import org.springblade.im.live.vo.VoiceChatUserVO;
import org.springblade.im.mapper.VoiceChatUserMapper;
import org.springblade.im.model.excel.VoiceChatUserAgentExcelVo;
import org.springblade.im.model.excel.VoiceChatUserExcelVo;
import org.springblade.im.service.IUserService;
import org.springblade.im.service.IVoiceChatFansService;
import org.springblade.im.service.IVoiceChatPayTemplateService;
import org.springblade.im.service.IVoiceChatUserService;
import org.springblade.im.user.entity.ImUser;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 声聊主播 服务实现类
 *
 * @author BladeX
 * @since 2021-03-23
 */
@Service
@Slf4j
public class VoiceChatUserServiceImpl extends ServiceImpl<VoiceChatUserMapper, VoiceChatUser> implements IVoiceChatUserService {

	@Autowired
	private IUserService userService;
	@Autowired
	private IVoiceChatPayTemplateService voiceChatPayTemplateService;
	@Autowired
	private IVoiceClient voiceClient;
	@Autowired
	private IVoiceChatFansService voiceChatFansService;

	private List<VoiceChatUserVO> getFansList (List<VoiceChatUserVO> userVOList) {
		List<Long> userIdList = new ArrayList<>();
		for (VoiceChatUserVO voiceChatUserVO : userVOList) {
			userIdList.add(voiceChatUserVO.getUserId());
		}
		Map<Long, Integer> fansCountMap = new HashMap<>();
		if (userIdList.size() > 0) {
			List<Map<String, Object>> list = voiceChatFansService.selectVoiceFansCount(userIdList);
			for (Map<String, Object> map : list) {
				Long userId = Long.parseLong(map.get("userId").toString());
				Integer count = Integer.parseInt(map.get("fansCount").toString());
				fansCountMap.put(userId, count);
			}
		}
		for (VoiceChatUserVO voiceChatUserVO : userVOList) {
			Integer fansCount = fansCountMap.get(voiceChatUserVO.getUserId());
			fansCount = fansCount == null ? 0 : fansCount;
			voiceChatUserVO.setFansUserCount(fansCount);
		}
		return userVOList;
	}

	@Override
	public IPage<VoiceChatUserVO> selectVoiceChatUserPage(IPage<VoiceChatUserVO> page, VoiceChatUserVO voiceChatUser) {
		QueryWrapper<VoiceChatUserVO> queryWrapper = getQueryWrapper(voiceChatUser);
		List<VoiceChatUserVO> userVOList = baseMapper.selectVoiceChatUserPage(page, queryWrapper);
		return page.setRecords(getFansList(userVOList));
	}

	@Override
	public VoiceChatUserVO selectVoiceChatUserOne(VoiceChatUserVO voiceChatUser) {
		QueryWrapper<VoiceChatUserVO> queryWrapper = getQueryWrapper(voiceChatUser);
		return baseMapper.selectVoiceChatUserPage(null, queryWrapper).get(0);
	}

	@Override
	public boolean saveUser(VoiceChatUser voiceChatUser) {
		Long userId = voiceChatUser.getUserId();
		ImUser user = userService.getById(userId);
		if (user == null) {
			return false;
		}
		VoiceChatUser db = getByUserId(userId);
		if (db != null) {
			// 主播已存在
			return false;
		}
		if (voiceChatUser.getPlatformCommission() == null) {
			String str = ParamCache.getValue(ParamConstant.VOICE_CHAT_PLATFORM_COMMISSION);
			if (str == null) {
				str = "80";
			}
			BigDecimal platformCommission = new BigDecimal(str);
			voiceChatUser.setPlatformCommission(platformCommission);
		}
		voiceChatUser.setOpenVoiceChat(true);
		voiceChatUser.setOpenText(true);
		voiceChatUser.setOpenAudio(true);
		voiceChatUser.setOpenVideo(true);
		return save(voiceChatUser);

	}

	@Override
	public boolean saveOrUpdateUser(VoiceChatUser voiceChatUser) {
		if (voiceChatUser.getId() == null) {
			return this.saveUser(voiceChatUser);
		}

		VoiceChatUser db = getById(voiceChatUser.getId());

		if (voiceChatUser.getIsRecommend() != null) {
			checkRecommend(db, voiceChatUser);
		}
		if (voiceChatUser.getUserStatus() != null) {
			checkUserStatus(db, voiceChatUser);
		}
		return updateById(voiceChatUser);
	}

	private QueryWrapper<VoiceChatUserVO> getQueryWrapper(VoiceChatUserVO voiceChatUser) {
		QueryWrapper<VoiceChatUserVO> queryWrapper = Condition.getQueryWrapper(voiceChatUser);
		if (Func.isNotBlank(voiceChatUser.getStartTime())) {
			queryWrapper.ge("create_time", voiceChatUser.getStartTime());
		}
		if (Func.isNotBlank(voiceChatUser.getEndTime())) {
			queryWrapper.lt("create_time", voiceChatUser.getEndTime());
		}
		if (voiceChatUser.getUserId() != null) {
			queryWrapper.eq("user_id", voiceChatUser.getUserId());
		}
		if (voiceChatUser.getUserStatus() != null) {
			queryWrapper.eq("user_status", voiceChatUser.getUserStatus());
		}
		if (voiceChatUser.getId() != null) {
			queryWrapper.eq("c.id", voiceChatUser.getId());
		}
		if (voiceChatUser.getIsRecommend() != null) {
			queryWrapper.eq("is_recommend", voiceChatUser.getIsRecommend());
		}
		if (voiceChatUser.getAgentId() != null) {
			queryWrapper.eq("agent_id", voiceChatUser.getAgentId());
		}
		return queryWrapper;
	}

	private VoiceChatUser getByUserId(Long userId) {
		VoiceChatUser voiceChatUser = new VoiceChatUser();
		voiceChatUser.setUserId(userId);
		return baseMapper.selectOne(new QueryWrapper<>(voiceChatUser).last(" limit 1"));
	}

	private void checkRecommend(VoiceChatUser db, VoiceChatUser voiceChatUser) {
		if (db.getIsRecommend() == 0 && voiceChatUser.getIsRecommend() == 1) {
			voiceChatUser.setRecommendTime(LocalDateTime.now());
			voiceClient.sendVoiceNotice(db.getUserId(), 1, IMConstants.MSG_TYPE_VOICE_RECOMMEND, "");
		} else if (db.getIsRecommend() == 1 && voiceChatUser.getIsRecommend() == 0) {
			List<VoiceChatPayTemplate> list = voiceChatPayTemplateService.getTemplateList();
			boolean voiceFlag = false; // 不修改
			boolean videoFlag = false;
			for (VoiceChatPayTemplate template : list) {
				if (template.getIsRecommend() == 1) { // 如果取消推荐的用户
					if (template.getPayType() == 1) {//音频
						if (db.getAudioPrice().compareTo(template.getPayMoney()) == 0) { //设置的价格在推荐里面
							voiceFlag = true; // 要修改
						}
					} else if (template.getPayType() == 2) { //影片
						if (template.getPayMoney().compareTo(db.getVideoPrice()) == 0) {
							videoFlag = true;
						}
					}
				}
			}

			if (voiceFlag) {
				for (VoiceChatPayTemplate template : list) {
					if (template.getPayType() == 1 && template.getIsRecommend() == 0) {
						voiceChatUser.setAudioPrice(template.getPayMoney());
						break;
					}
				}
			}
			if (videoFlag) {
				for (VoiceChatPayTemplate template : list) {
					if (template.getPayType() == 2 && template.getIsRecommend() == 0) {
						voiceChatUser.setVideoPrice(template.getPayMoney());
						break;
					}
				}
			}
			voiceClient.sendVoiceNotice(db.getUserId(), 2, IMConstants.MSG_TYPE_VOICE_RECOMMEND, "");
		}
	}

	private void checkUserStatus(VoiceChatUser dbUser, VoiceChatUser user) {
		if (user.getUserStatus() == 0 && dbUser.getUserStatus() == 1) {
			// 禁播
			String failureReason = user.getFailureReason();
			if (StringUtil.isBlank(user.getFailureReason())) {
				failureReason = "內容凡涉及黃、賭、毒等敏感資訊";
			}
			voiceClient.sendVoiceNotice(dbUser.getUserId(), 2, IMConstants.MSG_TYPE_VOICE_STATUS, failureReason);
		} else if (user.getUserStatus() == 1 && dbUser.getUserStatus() == 0) {
			// 解禁
			voiceClient.sendVoiceNotice(dbUser.getUserId(), 1, IMConstants.MSG_TYPE_VOICE_STATUS, "");
		}
	}

	@Override
	public List<Long> getAgentAnchorList(Long agentId) {
		return this.lambdaQuery().eq(VoiceChatUser::getAgentId, agentId).list().stream().map(VoiceChatUser::getUserId).collect(Collectors.toList());
	}

	@Override
	public List<VoiceChatUserAgentExcelVo> exportAuthorList(VoiceChatUserVO voiceChatUserVO) {
		QueryWrapper<VoiceChatUserVO> queryWrapper = getQueryWrapper(voiceChatUserVO);
		List<VoiceChatUserVO> list = baseMapper.exportVoiceChatUser(queryWrapper);
		List<VoiceChatUserAgentExcelVo> voiceChatUserVOS = new LinkedList<>();
		list.stream().forEach(item -> {
			VoiceChatUserAgentExcelVo voiceChatUserExcelVo = new VoiceChatUserAgentExcelVo();
			BeanUtil.copy(item, voiceChatUserExcelVo);
			voiceChatUserExcelVo.setUserStatus(UserStatus.getEnumByCode(item.getUserStatus()).getDesc());
			voiceChatUserExcelVo.setIsRecommend(YesNoEnum.acquireByCode(item.getUserStatus()).getValue());
			voiceChatUserVOS.add(voiceChatUserExcelVo);
		});
		return voiceChatUserVOS;
	}

	@Override
	public List<VoiceChatUserExcelVo> exportVoiceChatUserList(VoiceChatUserVO voiceChatUserVO) {
		QueryWrapper<VoiceChatUserVO> queryWrapper = getQueryWrapper(voiceChatUserVO);
		List<VoiceChatUserVO> list = baseMapper.exportVoiceChatUser(queryWrapper);
		List<VoiceChatUserExcelVo> voiceChatUserVOS = new LinkedList<>();
		list.forEach(item -> {
			VoiceChatUserExcelVo voiceChatUserExcelVo = new VoiceChatUserExcelVo();
			BeanUtil.copy(item, voiceChatUserExcelVo);
			voiceChatUserExcelVo.setUserStatus(UserStatus.getEnumByCode(item.getUserStatus()).getDesc());
			voiceChatUserExcelVo.setIsRecommend(YesNoEnum.acquireByCode(item.getUserStatus()).getValue());
			voiceChatUserVOS.add(voiceChatUserExcelVo);
		});
		return voiceChatUserVOS;
	}

	@Override
	public boolean cleanVoiceChatUserAgent(Long anentId) {
		return this.lambdaUpdate().eq(VoiceChatUser::getAgentId, anentId).set(VoiceChatUser::getAgentId, 0).update();
	}

	@Override
	public List<VoiceChatUserVO> getAgentVoiceChatUserList(Long agentId, Long userId, String nickName) {
		return baseMapper.selectAgentVoiceChatUserList(agentId, userId, nickName);
	}

	@Override
	public List<VoiceChatUser> getVoiceChatUserList(Set<Long> userIds) {
		return this.lambdaQuery().in(VoiceChatUser::getUserId, userIds).list();
	}

}
