package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.live.entity.VoiceChatFans;
import org.springblade.im.live.vo.VoiceChatSubscribe;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.FansListDTO;
import org.springblade.live.model.vo.VoiceChatSubscribeCountVO;
import org.springblade.live.model.vo.VoiceChatUserInfoVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
public interface VoiceChatFansService extends IService<VoiceChatFans> {

    /**
     * @param voiceChatUserId 关注的用户ID
     * @param fansUserId 粉丝ID
     * @return 是否关注成功
     */
    boolean subscribe(Long voiceChatUserId, Long fansUserId);

    /**
     * @param voiceChatUserId 取消关注的用户ID
     * @param fansUserId 粉丝ID
     * @return 是否取消关注成功
     */
    boolean unSubscribe(Long voiceChatUserId, Long fansUserId);

    /**
     * @param pageDTO 分页参数
     * @param fansUserId 粉丝ID
     * @return 追踪主播用户信息
     */
    List<VoiceChatSubscribe> getSubscribeList(PageDTO pageDTO, Long fansUserId);

    /**
     * 点击头像查看主播
     * @param userId 登录用户
     * @param voiceChatUserId 主播用户
     * @return 主播信息
     */
    VoiceChatUserInfoVO getUserInfo(Long userId, Long voiceChatUserId);

    /**
     * 获取粉丝列表
     * @param userId 主播用户
     * @param fansListDTO 分页对象
     * @return 粉丝列表
     */
    List<Map<String, Object>> getFansList(Long userId, FansListDTO fansListDTO);

	/**
	 * 获取追踪数量
	 * @param userId 用户Id
	 * @return
	 */
	VoiceChatSubscribeCountVO getSubscribeCount(Long userId);
}
