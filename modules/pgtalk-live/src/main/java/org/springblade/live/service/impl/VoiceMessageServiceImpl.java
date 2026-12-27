package org.springblade.live.service.impl;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.voicechat.VoiceChatCacheManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.live.dto.VoiceChatUserDTO;
import org.springblade.im.live.entity.VoiceChatRoom;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.enums.VoiceChatType;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.live.service.VoiceChatRoomService;
import org.springblade.live.service.VoiceMessageService;
import org.springblade.live.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Tyd
 * @date 2021/03/25 11:09
 */
@Slf4j
@Service
public class VoiceMessageServiceImpl implements VoiceMessageService {

    @Autowired
    private MessageFactory messageFactory;
    @Autowired
    private VoiceChatCacheManger voiceChatCacheManger;
    @Autowired
    private VoiceChatRoomService voiceChatRoomService;

    @Override
    public String getConsumeMessage(BigDecimal consumerMoney, String time, BigDecimal price, Integer chatType) {
        StringBuilder stringBuilder = new StringBuilder();
        VoiceChatType voiceChatType = VoiceChatType.getByCode(chatType);
        stringBuilder.append(voiceChatType.name);
        stringBuilder.append("通話結束，時長");
        stringBuilder.append(time);
        stringBuilder.append("\n單價：");
        stringBuilder.append(price);
        stringBuilder.append("魅力值/分鐘\n");
        stringBuilder.append("本次一共消費：");
        stringBuilder.append(consumerMoney);
        stringBuilder.append("魅力值");
        return stringBuilder.toString();
    }

    @Override
    public String getDescription(VoiceChatUser voiceChatUser) {
        StringBuilder description = new StringBuilder();
        boolean flag = false;
        if (voiceChatUser.getOpenVideo()) {
            description.append("視訊聊天：");
            description.append(voiceChatUser.getVideoPrice());
            description.append("魅力值/分鐘");
            flag = true;
        }
        if (voiceChatUser.getOpenAudio()) {
            if (flag) {
                description.append("\n");
            }
            description.append("語音聊天：");
            description.append(voiceChatUser.getAudioPrice());
            description.append("魅力值/分鐘");
            flag = true;
        }
        if (voiceChatUser.getOpenText()) {
            if (flag) {
                description.append("\n");
            }
            description.append("文字聊天：");
            description.append(voiceChatUser.getTextPrice());
            description.append("魅力值/條");
        }
        return description.toString();
    }

    @Override
    public boolean isUpdate(VoiceChatUser voiceChatUser, VoiceChatUserDTO voiceChatUserDTO) {
        if (voiceChatUser == null || voiceChatUser.getId() == null) {
            return true;
        }
        boolean update = false;
        // 开关
        if (voiceChatUser.getOpenAudio().booleanValue() != voiceChatUserDTO.getOpenAudio()) {
            update = true;
        }
        if (voiceChatUser.getOpenText().booleanValue() != voiceChatUserDTO.getOpenText()) {
            update = true;
        }
        if (voiceChatUser.getOpenVideo().booleanValue() != voiceChatUserDTO.getOpenVideo()) {
            update = true;
        }
        //价格
        if (!voiceChatUser.getAudioPrice().equals(voiceChatUserDTO.getAudioPrice())) {
            update = true;
        }
        if (!voiceChatUser.getTextPrice().equals(voiceChatUserDTO.getTextPrice())) {
            update = true;
        }
        if (!voiceChatUser.getVideoPrice().equals(voiceChatUserDTO.getVideoPrice())) {
            update = true;
        }
        if (voiceChatUserDTO.getAudioUrl() == null) {
            voiceChatUserDTO.setAudioUrl("");
        }
        if (voiceChatUserDTO.getVideoUrl() == null) {
            voiceChatUserDTO.setVideoUrl("");
        }
        if (voiceChatUserDTO.getIntroduce() == null) {
            voiceChatUserDTO.setIntroduce("");
        }
        if (voiceChatUserDTO.getWelcomeMsg() == null) {
            voiceChatUserDTO.setWelcomeMsg("");
        }
        // 视频、视频地址
        if (!voiceChatUserDTO.getAudioUrl().equals(voiceChatUser.getAudioUrl())) {
            update = true;
        }
        if (!voiceChatUserDTO.getVideoUrl().equals(voiceChatUser.getVideoUrl())) {
            update = true;
        }
        // 个人介绍
        if (!voiceChatUserDTO.getIntroduce().equals(voiceChatUser.getIntroduce())) {
            update = true;
        }
        // 欢迎语
        if (!voiceChatUserDTO.getWelcomeMsg().equals(voiceChatUser.getWelcomeMsg())) {
            update = true;
        }
        log.info("检查是否更新:{},{},{}", JSONObject.toJSONString(voiceChatUser), JSONObject.toJSONString(voiceChatUserDTO), update);
        return update;
    }

    @Override
    public void updateOfflineStartMsg(ImUser loginUser, VoiceChatUser voiceChatUser) {

        List<VoiceChatRoom> userList = voiceChatRoomService.getVoiceChatRoomList(loginUser.getId());
        List<String> msgList = new ArrayList<>();
        // 扩散写, 主播修改内容
        List<Long> userIdList = new ArrayList<>();
        for (VoiceChatRoom voiceChatRoom : userList) {
            long userId = voiceChatRoom.getUserId();
            List<ImMessage> list = getStartMsg(voiceChatUser, loginUser, userId);
//            for (ImMessage message : list) {
//                // 消息持久化
//                producerManger.sendStoreMsgByGroup(message);
//            }
            String startMsg = JSONObject.toJSONString(list);
            msgList.add(startMsg);
            userIdList.add(userId);
        }
        voiceChatCacheManger.updateOfflineStartMsgBatch(userIdList, msgList, voiceChatUser.getUserId());

    }

    @Override
    public List<ImMessage> getStartMsg(VoiceChatUser voiceChatUserInfo, ImUser voiceUser, Long userId) {
    	Long sendTime = System.currentTimeMillis();
        List<ImMessage> list = new ArrayList<>();
        if (StringUtils.isNotBlank(voiceChatUserInfo.getIntroduce())) {
            list.add(messageFactory.voiceChatIntroductionMessage(voiceUser, userId, voiceChatUserInfo.getIntroduce(),sendTime));
            sendTime++;
        }
        if (StringUtils.isNotBlank(voiceChatUserInfo.getAudioUrl())) {
            list.add(messageFactory.voiceChatAudioMessage(voiceUser, userId, voiceChatUserInfo.getAudioUrl(), voiceChatUserInfo.getAudioTime(),sendTime));
			sendTime++;
        }
        if (StringUtils.isNotBlank(voiceChatUserInfo.getVideoUrl())) {
            list.add(messageFactory.voiceChatVideoMessage(voiceUser, userId, voiceChatUserInfo.getVideoUrl(), voiceChatUserInfo.getVideoCover(), voiceChatUserInfo.getVideoTime(),sendTime));
			sendTime++;
        }
        String description = getDescription(voiceChatUserInfo);
        if (StringUtils.isNotBlank(description)) {
            list.add(messageFactory.voiceChatDescriptionMessage(voiceUser, userId, description,sendTime));
			sendTime++;
        }
        if (StringUtils.isNotBlank(voiceChatUserInfo.getWelcomeMsg())) {
            list.add(messageFactory.voiceChatWelcomeMessage(voiceUser, userId, voiceChatUserInfo.getWelcomeMsg(),sendTime));
        }
        return list;
    }
}
