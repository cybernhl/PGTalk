package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.im.live.entity.VoiceChatRoom;
import org.springblade.im.live.vo.VoiceChatUserAppVO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.VoiceTextDTO;
import org.springblade.live.model.vo.EnterVoiceRoomVO;
import org.springblade.live.model.vo.VoiceOrderInfo;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface VoiceChatRoomService extends IService<VoiceChatRoom> {
    /**
     * 进入聊天室
     *
     * @param userId 登录用户
     * @param voiceUserId 主播Id
     * @return 是否成功
     */
	EnterVoiceRoomVO enterRoom(Long userId, Long voiceUserId);

    /**
     * 发起音视频聊天
     *
     * @param userId          登录用户
     * @param voiceChatUserId 主播
     * @param chatType        0 文字 1 音频 2 视频
     * @return 离线、忙碌、在线
     */
    Map<String, Object> startAudioVideoChat(Long userId, Long voiceChatUserId, Integer chatType);

    /**
     * 发送文本消息
     *
     * @param user         登录用户
     * @param voiceTextDTO 文本协议
     * @return
     */
    Map<String, Object> sendVoiceText(ImUser user, VoiceTextDTO voiceTextDTO);

    /**
     * 挂断音视频聊天
     *
     * @param loginUser   登录用户
     * @param orderNumber 订单号
     * @param ts
     * @return 离线、忙碌、在线
     */
    boolean stopAudioVideoChat(ImUser loginUser, String orderNumber, Integer ts);

    /**
     * 加入音视频通话
     *
     * @param orderNumber 订单号（频道号）
     * @param userId      加入通话的用户ID
     * @param timestamp   加入时间
     */
    void joinAudioVideoChat(String orderNumber, long userId, Integer timestamp);

    /**
     * @param longUserId 登录用户
     * @param userId     通话对方用户
     * @param chatType   聊天类型
     * @return VoiceOrderInfo
     */
    VoiceOrderInfo getOrderInfo(Long longUserId, Long userId, Integer chatType);

    /**
     * 获取订单明细
     *
     * @param orderNumber 订单号
     * @return VoiceOrderInfo
     */
    VoiceOrderInfo getOrderDetail(String orderNumber);

    void updateRoom(Long userId, Long voiceUserId, Boolean status);

    /**
     * 删除记录
     *
     * @param id 记录Id
     * @return
     */
    boolean deleteRecord(Long id) throws IOException;


    /**
     * 获取我接待的
     *
     * @param userId 登录用户
     * @return 记录明细
     */
    List<VoiceChatUserAppVO> getVoiceRecords(PageDTO pageDTO, Long userId);

    /**
     * 获取聊天室
     *
     * @param userId 用户Id
     * @return 聊天室列表
     */
    List<VoiceChatRoom> getVoiceChatRoomList(Long userId);

    /**
     * 获取免费通话信息
     * @param user 登录用户
     * @return 免费时间
     */
    Map<String, Object> getFreeVoiceInfo(Long userId);

	/**
	 * 置顶聊天
	 * @param userId
	 * @param voiceUserId
	 */
	boolean setTop(Long userId, Long voiceUserId, int type);

	/**
	 * 获取声聊聊天室
	 * @param userId
	 * @param voiceUserId
	 * @return
	 */
	VoiceChatRoom getVoiceChatRoom(Long userId, Long voiceUserId);

	@RedisLock(value = "VoiceChat:", param = "#channelName")
	void handlingVoiceChat(Integer eventType, Long uid, String channelName, Integer ts);
}
