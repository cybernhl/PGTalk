package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.live.dto.VoiceChatUserDTO;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.enums.ChatStatus;
import org.springblade.im.live.enums.UserStatus;
import org.springblade.im.live.enums.VoiceChatType;
import org.springblade.im.live.vo.VoiceChatUserAppVO;
import org.springblade.im.mapper.VoiceChatUserMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.service.VoiceChatPayTemplateService;
import org.springblade.live.service.VoiceChatUserService;
import org.springblade.live.service.VoiceMessageService;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 声聊主播 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
@Service
public class VoiceChatUserServiceImpl extends ServiceImpl<VoiceChatUserMapper, VoiceChatUser> implements VoiceChatUserService {

	@Autowired
	private VoiceMessageService voiceMessageService;
	@Autowired
	private VoiceChatPayTemplateService templateService;

	@Override
	public VoiceChatUser createVoiceChatUser(long userId) {
		VoiceChatUser voiceChatUser = getOne(new QueryWrapper<>(new VoiceChatUser().setUserId(userId)));
		if (voiceChatUser != null) {
			return voiceChatUser;
		}
		Map<Integer, BigDecimal> minPayTemplate = templateService.getMinPayTemplate(null);
		BigDecimal audioPrice = minPayTemplate.getOrDefault(VoiceChatType.AUDIO.value, BigDecimal.ZERO);
		BigDecimal videoPrice = minPayTemplate.getOrDefault(VoiceChatType.VIDEO.value, BigDecimal.ZERO);
		BigDecimal textPrice = minPayTemplate.getOrDefault(VoiceChatType.TEXT.value, BigDecimal.ZERO);
		String str = ParamCache.getValue(ParamConstant.VOICE_CHAT_PLATFORM_COMMISSION);
		if (str == null) {
			str = "80";
		}
		BigDecimal platformCommission = new BigDecimal(str);
		voiceChatUser =
			new VoiceChatUser()
				.setUserId(userId)
				.setOpenVoiceChat(true)
				.setOpenAudio(true)
				.setOpenVideo(true)
				.setOpenText(true)
				.setAudioPrice(audioPrice)
				.setVideoPrice(videoPrice)
				.setTextPrice(textPrice)
				.setCreateTime(new Date())
				.setUpdateTime(new Date())
				.setPlatformCommission(platformCommission);
		save(voiceChatUser);
		return voiceChatUser;
	}

	@Override
	@Transactional
	public boolean submitVoiceChatUser(VoiceChatUserDTO voiceChatUserDTO, Long loginUserId) {
		// 2. 更新主播记录
		VoiceChatUser voiceChatUser = new VoiceChatUser();
		voiceChatUser.setUserId(loginUserId);
		VoiceChatUser chatUser = baseMapper.selectOne(new QueryWrapper<>(voiceChatUser));
		if (chatUser != null) {
			voiceChatUser = chatUser;
		} else {
			// 设置用户状态
			voiceChatUser.setUserStatus(UserStatus.NORMAL.getStatus());
			voiceChatUser.setCreateTime(DateUtil.now());
			// 默认手续费 80%
			String str = ParamCache.getValue(ParamConstant.VOICE_CHAT_PLATFORM_COMMISSION);
			if (str == null) {
				str = "80";
			}
			BigDecimal platformCommission = new BigDecimal(str);
			voiceChatUser.setPlatformCommission(platformCommission);
		}
		ImUser loginUser = PGTalkUserCache.getImUser(loginUserId);
		if (loginUser == null) {
			return false;
		}
		// 2.2 检查记录是否更新
		boolean update = voiceMessageService.isUpdate(voiceChatUser, voiceChatUserDTO);
		// 2.3 更新记录
		voiceChatUser = setBaseInfo(voiceChatUser, voiceChatUserDTO);
		boolean success = saveOrUpdate(voiceChatUser);
		// 2.4 记录聊天记录离线消息
		if (update) {
			voiceMessageService.updateOfflineStartMsg(loginUser, voiceChatUser);
		}
		return success;
	}

	@Override
	public VoiceChatUserDTO getSubmitInfo(Long userId) {
		VoiceChatUser voiceChatUser = this.lambdaQuery().eq(VoiceChatUser::getUserId, userId).one();
		if (voiceChatUser == null) {
			// 未申请过，默认值
			Map<Integer, BigDecimal> payData = templateService.getMinPayTemplate(0);
			voiceChatUser = new VoiceChatUser()
				.setOpenVoiceChat(false).setOpenAudio(false).setOpenVideo(false).setOpenText(false)
				.setIsRecommend(0)
				.setAudioPrice(payData.get(VoiceChatType.AUDIO.value))
				.setVideoPrice(payData.get(VoiceChatType.VIDEO.value))
				.setTextPrice(payData.get(VoiceChatType.TEXT.value));
		}
		return getBaseInfo(voiceChatUser);
	}

	@Override
	public VoiceChatUser getByUserId(Long userId) {
		VoiceChatUser voiceChatUser = baseMapper.selectOne(new QueryWrapper<>(new VoiceChatUser().setUserId(userId)));
		if (voiceChatUser == null) {
			return createVoiceChatUser(userId);
		}
		return voiceChatUser;
	}

	@Override
	public boolean addFansUserCount(Long userId) {
		Integer count = baseMapper.addFansUserCount(userId);
		return count != null && count > 0;
	}

	@Override
	public boolean removeFansUserCount(Long userId) {
		Integer count = baseMapper.removeFansUserCount(userId);
		return count != null && count > 0;
	}

	@Override
	public PgPage<VoiceChatUserAppVO> getRecommendUser(PageDTO pageDTO, Long userId, Integer type, String nickName) {
		IPage<VoiceChatUserAppVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		List<VoiceChatUserAppVO> list = baseMapper.selectRecommendUser(page, userId, type,nickName);
		if (type == 1) {
			list = getList(list);
		}
		page.setRecords(list);
		return PgPage.of(page);
	}

	@Override
	public PgPage<VoiceChatUserAppVO> getDiscoveryUser(PageDTO pageDTO, Long userId, Integer type, String nickName) {
		IPage<VoiceChatUserAppVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		List<VoiceChatUserAppVO> list = baseMapper.selectDiscoveryUser(page, userId, type,nickName);
		if (type == 3) {
			list = getList(list);
		}
		page.setRecords(list);
		return PgPage.of(page);
	}

	@Override
	public PgPage<VoiceChatUserAppVO> getSubscribeUser(PageDTO pageDTO, Long userId, Integer type, String nickName) {
		IPage<VoiceChatUserAppVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		List<VoiceChatUserAppVO> list = baseMapper.selectSubscribeUser(page, userId, type,nickName);
		page.setRecords(list);
		return PgPage.of(page);
	}

	@Override
	public void updateChatStatus(VoiceChatUser voiceChatUser, ChatStatus chatStatus) {
		if (voiceChatUser != null) {
			update(new VoiceChatUser()
				.setChatStatus(chatStatus.value)
				.setOperator(voiceChatUser.getOperator())
				.setUpdateTime(voiceChatUser.getUpdateTime()), new QueryWrapper<>(new VoiceChatUser().setId(voiceChatUser.getId())));
		}
	}

	@Override
	public VoiceChatUserAppVO getVoiceUserOne(Long voiceUserId, Long userId) {
		return baseMapper.selectVoiceUser(voiceUserId, userId);
	}

	private VoiceChatUser setBaseInfo(VoiceChatUser voiceChatUser, VoiceChatUserDTO voiceChatUserDTO) {

		return voiceChatUser
			.setOpenVoiceChat(voiceChatUserDTO.getOpenVoiceChat())

			.setCover(voiceChatUserDTO.getCover())
			.setIntroduce(voiceChatUserDTO.getIntroduce())
			.setWelcomeMsg(voiceChatUserDTO.getWelcomeMsg())
			.setFinishMsg(voiceChatUserDTO.getFinishMsg())

			.setOpenText(voiceChatUserDTO.getOpenText())
			.setTextPrice(voiceChatUserDTO.getTextPrice())

			.setOpenVideo(voiceChatUserDTO.getOpenVideo())
			.setVideoUrl(voiceChatUserDTO.getVideoUrl())
			.setVideoPrice(voiceChatUserDTO.getVideoPrice())
			.setVideoCover(voiceChatUserDTO.getVideoCover())
			.setVideoTime(voiceChatUserDTO.getVideoTime())

			.setOpenAudio(voiceChatUserDTO.getOpenAudio())
			.setAudioPrice(voiceChatUserDTO.getAudioPrice())
			.setAudioUrl(voiceChatUserDTO.getAudioUrl())
			.setAudioTime(voiceChatUserDTO.getAudioTime());

	}

	private VoiceChatUserDTO getBaseInfo(VoiceChatUser voiceChatUser) {
		VoiceChatUserDTO voiceChatUserDTO = new VoiceChatUserDTO();
		voiceChatUserDTO
			.setOpenVoiceChat(voiceChatUser.getOpenVoiceChat())
			.setCover(voiceChatUser.getCover())
			.setIntroduce(voiceChatUser.getIntroduce())
			.setWelcomeMsg(voiceChatUser.getWelcomeMsg())
			.setFinishMsg(voiceChatUser.getFinishMsg())

			.setOpenText(voiceChatUser.getOpenText())
			.setTextPrice(voiceChatUser.getTextPrice())

			.setOpenVideo(voiceChatUser.getOpenVideo())
			.setVideoUrl(voiceChatUser.getVideoUrl())
			.setVideoPrice(voiceChatUser.getVideoPrice())
			.setVideoCover(voiceChatUser.getVideoCover())
			.setVideoTime(voiceChatUser.getVideoTime())

			.setOpenAudio(voiceChatUser.getOpenAudio())
			.setAudioUrl(voiceChatUser.getAudioUrl())
			.setAudioPrice(voiceChatUser.getAudioPrice())
			.setAudioTime(voiceChatUser.getAudioTime());
		if (voiceChatUser.getId() == null) {
			voiceChatUserDTO.setFirst(1);
		} else {
			voiceChatUserDTO.setFirst(0);
		}
		return voiceChatUserDTO;
	}

	private List<VoiceChatUserAppVO> getList(List<VoiceChatUserAppVO> list) {
		List<VoiceChatUserAppVO> incomeList = new ArrayList<>();
		List<VoiceChatUserAppVO> randomList = new ArrayList<>();
		for (VoiceChatUserAppVO vo : list) {
			if (vo.getYesterdayIncome() == null) {
				vo.setYesterdayIncome(BigDecimal.ZERO);
			}
			if (vo.getSort() != null && vo.getSort() < 9999) {
				incomeList.add(vo);
			} else if (vo.getYesterdayIncome().compareTo(BigDecimal.ZERO) > 0) {
				incomeList.add(vo);
			}else {
				randomList.add(vo);
			}
		}
		if (list.size() > 0) {
			Collections.shuffle(randomList);
		}
		incomeList.addAll(randomList);
		return incomeList;
	}
}
