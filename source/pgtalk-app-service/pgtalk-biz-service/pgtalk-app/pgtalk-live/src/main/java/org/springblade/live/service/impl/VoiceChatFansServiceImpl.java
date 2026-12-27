package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.live.entity.VoiceChatFans;
import org.springblade.im.live.enums.VoiceChatEventType;
import org.springblade.im.live.vo.VoiceChatSubscribe;
import org.springblade.im.mapper.VoiceChatFansMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.live.model.dto.FansListDTO;
import org.springblade.live.model.vo.VoiceChatSubscribeCountVO;
import org.springblade.live.model.vo.VoiceChatUserInfoVO;
import org.springblade.live.service.IVoiceChatReportDataService;
import org.springblade.live.service.VoiceChatFansService;
import org.springblade.live.service.VoiceChatUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
@Service
public class VoiceChatFansServiceImpl extends ServiceImpl<VoiceChatFansMapper, VoiceChatFans> implements VoiceChatFansService {

	@Autowired
	private VoiceChatUserService voiceChatUserService;
	@Autowired
	private IVoiceChatReportDataService voiceChatReportDataService;

	private VoiceChatFans getVoiceChatFans(Long voiceChatUserId, Long fansUserId) {
		return lambdaQuery()
			.eq(VoiceChatFans::getVoiceChatUserId, voiceChatUserId)
			.eq(VoiceChatFans::getFansUserId, fansUserId)
			.one();
	}

	@Transactional
	@Override
	public boolean subscribe(Long voiceChatUserId, Long fansUserId) {
		ImUser user = PGTalkUserCache.getImUser(voiceChatUserId);
		if (user == null) {
			return false;
		}
		VoiceChatFans fans = getVoiceChatFans(voiceChatUserId, fansUserId);
		if (fans == null) {
			fans = new VoiceChatFans()
				.setVoiceChatUserId(voiceChatUserId)
				.setFansUserId(fansUserId);
		}
		fans.setSubscribeTime(LocalDateTime.now());
		fans.setIsSubscribe(true);
		boolean success = saveOrUpdate(fans);
		if (!success) {
			return false;
		}
		success = voiceChatUserService.addFansUserCount(voiceChatUserId);
		voiceChatReportDataService.updateReportData(voiceChatUserId, VoiceChatEventType.追踪, BigDecimal.ZERO);
		return success;
	}

	@Transactional
	@Override
	public boolean unSubscribe(Long voiceChatUserId, Long fansUserId) {
		VoiceChatFans fans = getVoiceChatFans(voiceChatUserId, fansUserId);
		if (fans == null) {
			return true;
		}
		fans.setIsSubscribe(false);
		boolean success = updateById(fans);
		if (!success) {
			return false;
		}
		success = voiceChatUserService.removeFansUserCount(voiceChatUserId);
		voiceChatReportDataService.updateReportData(voiceChatUserId, VoiceChatEventType.取消追踪, BigDecimal.ZERO);
		return success;
	}

	@Override
	public List<VoiceChatSubscribe> getSubscribeList(PageDTO pageDTO, Long fansUserId) {
		Page<VoiceChatSubscribe> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return baseMapper.getSubscribeList(page, fansUserId);
	}

	@Override
	public VoiceChatUserInfoVO getUserInfo(Long userId, Long voiceChatUserId) {
		VoiceChatUserInfoVO userInfoVO = new VoiceChatUserInfoVO();
		Integer count = baseMapper.selectCount(new QueryWrapper<>(new VoiceChatFans().setVoiceChatUserId(voiceChatUserId).setIsSubscribe(true)));
		VoiceChatFans fans = getVoiceChatFans(voiceChatUserId, userId);
		int subscribeStatus = 0;
		if (fans != null && fans.getIsSubscribe()) {
			subscribeStatus = 1;
		}
		userInfoVO.setUserId(voiceChatUserId);
		userInfoVO.setFansCount(count == null ? 0 : count);
		userInfoVO.setSubscribeStatus(subscribeStatus);
		return userInfoVO;
	}

	@Override
	public List<Map<String, Object>> getFansList(Long userId, FansListDTO fansListDTO) {
		IPage<Map<String, Object>> page = new Page<>(fansListDTO.getPageNo(), fansListDTO.getPageSize());
		return baseMapper.selectFansList(page, userId);
	}

	@Override
	public VoiceChatSubscribeCountVO getSubscribeCount(Long userId) {
		Integer fansCount = baseMapper.selectFansCount(userId);
		Integer subscribeCount = baseMapper.selectSubscribeCount(userId);
		VoiceChatSubscribeCountVO subscribeCountVO = new VoiceChatSubscribeCountVO();
		subscribeCountVO.setFansCount(fansCount == null ? 0 : fansCount);
		subscribeCountVO.setSubscribeCount(subscribeCount == null ? 0: subscribeCount);
		return subscribeCountVO;
	}
}
