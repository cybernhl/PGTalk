package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.live.dto.VoiceChatUserDTO;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.enums.ChatStatus;
import org.springblade.im.live.vo.VoiceChatUserAppVO;
import org.springblade.im.user.entity.ImUser;

/**
 * <p>
 * 声聊主播 服务类
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
public interface VoiceChatUserService extends IService<VoiceChatUser> {

	VoiceChatUser createVoiceChatUser(long userId);

	/**
     * 提交信息
     *
     * @param voiceChatUserDTO 声播用户信息
     * @param userId             声播用户
     * @return 是否成功
     */
    boolean submitVoiceChatUser(VoiceChatUserDTO voiceChatUserDTO, Long userId);

    /**
     * 获取
     *
     * @param userId 声播用户id
     * @return 声播用户信息
     */
    VoiceChatUserDTO getSubmitInfo(Long userId);

    /**
     * 获取声播
     *
     * @param userId 声播用户id
     * @return 声播用户记录
     */
    VoiceChatUser getByUserId(Long userId);

    /**
     * 粉丝数递增
     *
     * @param userId 声播
     * @return 是否成功
     */
    boolean addFansUserCount(Long userId);

    /**
     * 粉丝数递减
     *
     * @param userId 声播
     * @return 是否成功
     */
    boolean removeFansUserCount(Long userId);

    /**
     * 推荐
     *
     * @param pageDTO 分页
     * @param userId  登录用户
     * @param nickName
	 * @return 主播
     */
    PgPage<VoiceChatUserAppVO> getRecommendUser(PageDTO pageDTO, Long userId, Integer type, String nickName);

    /**
     * 发现
     *
     * @param pageDTO 分页
     * @param userId  登录用户
     * @param nickName
	 * @return 主播
     */
    PgPage<VoiceChatUserAppVO> getDiscoveryUser(PageDTO pageDTO, Long userId, Integer type, String nickName);

    /**
     * 追踪
     *
     * @param pageDTO 分页
     * @param userId  登录用户
     * @param nickName
	 * @return 主播
     */
    PgPage<VoiceChatUserAppVO> getSubscribeUser(PageDTO pageDTO, Long userId, Integer type, String nickName);

	/**
	 * 更新主播状态
	 * @param voiceChatUser 主播
	 * @param chatStatus 聊天状态
	 */
	void updateChatStatus(VoiceChatUser voiceChatUser, ChatStatus chatStatus);

	/**
	 * 获取主播信息
	 * @param voiceUserId
	 * @return
	 */
	VoiceChatUserAppVO getVoiceUserOne(Long voiceUserId, Long userId);
}
