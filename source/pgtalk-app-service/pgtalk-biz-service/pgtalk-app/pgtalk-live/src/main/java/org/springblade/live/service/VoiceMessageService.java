package org.springblade.live.service;

import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.live.dto.VoiceChatUserDTO;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.user.entity.ImUser;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Tyd
 * @date 2021/03/25 11:09
 */
public interface VoiceMessageService {

    /**
     * 消费消息
     * @param consumerMoney 消费金额
     * @param time 时间
     * @param price 价格
     * @param chatType 聊天类型
     * @return 消息内容
     */
    String getConsumeMessage(BigDecimal consumerMoney, String time, BigDecimal price,Integer chatType);

    /**
     * 项目介绍
     * @param voiceChatUser 主播用户
     * @return 项目介绍
     */
    String getDescription(VoiceChatUser voiceChatUser);

    /**
     * 是否更新
     * @param voiceChatUser 原对象
     * @param voiceChatUserDTO 修改对象
     * @return 是否修改
     */
    boolean isUpdate(VoiceChatUser voiceChatUser, VoiceChatUserDTO voiceChatUserDTO);

    /**
     * 批量修改开场白
     * @param user 主播用户
     * @param voiceChatUser 主播
     */
    void updateOfflineStartMsg(ImUser user, VoiceChatUser voiceChatUser);

    /**
     * 获取开场白
     * @param voiceChatUserInfo 主播用户信息
     * @param voiceUser 主播用户
     * @param userId 登录用户
     * @return 开场白
     */
    List<ImMessage> getStartMsg(VoiceChatUser voiceChatUserInfo, ImUser voiceUser, Long userId);
}
