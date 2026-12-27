package org.springblade.im.connnection.service.voice;

import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.voicechat.VoiceChatCacheManger;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;

import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springblade.common.mq.entity.ImMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * @author Tyd
 * @date 2021/03/31 9:33
 */
@Slf4j
@Service
public class VoiceService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private VoiceChatCacheManger voiceChatCacheManger;
	@Autowired
	private EncryptUtil encryptUtil;
	@Autowired
	private ImSocketConfig imSocketConfig;

//    /**
//     * 更新声聊主播聊天状态
//     *
//     * @param userId 用户Id
//     * @param online 是否在线
//     */
//    public void updateVoiceStatus(long userId, boolean online) {
//        List<Map<String, Object>> list = jdbcTemplate.queryForList("select * from im_voice_chat_user where user_id = ? limit 1", userId);
//        if (list.size() == 0) {
//            return;
//        }
//        Map<String, Object> voiceChatUser = list.get(0);
//        boolean openVoiceChat = Boolean.parseBoolean(voiceChatUser.get("open_voice_chat").toString());
//        if (!openVoiceChat) {
//            return;
//        }
//        jdbcTemplate.update("update im_voice_chat_user set chat_status = ? where user_id = ?", online ? 1 : 0, userId);
//    }

    /**
     * 推送声聊消息
     *
     * @param client
     * @param userId
     */
    public void sendVoiceUnreadCount(SocketIOClient client, long userId) {
        log.info("推送声聊红点未读数量{}", userId);
        int count = getVoiceMsgCount(userId);
        if (count > 0) {
            ImMessage noticeMessage = voiceUnReadCountMessage(userId, count);
            noticeMessage.setSendTime(System.currentTimeMillis());
            client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
                @Override
                public void onSuccess(String result) {
                    log.info("{}接收成功, 推送声聊红点未读数量,{}", userId, count);
                }

                @Override
                public void onTimeout() {
                    log.info("{}推送声聊红点未读数量超时", userId);
                }
            }, encryptUtil.encrypt(JSONObject.toJSONString(noticeMessage), imSocketConfig.getChatSecretKey()));
        }
    }


    /**
     * 声聊红点
     *
     * @author Tyd
     * @date 2020/4/11 14:52
     */
    public ImMessage voiceUnReadCountMessage(long userId, Integer msgCount) {
        ImMessage msg = new ImMessage();
        msg.setDestId(userId);
        msg.setFromId(IMConstants.ROBOT_ID);
        msg.setFromName(IMConstants.ROBOT_NAME);
        msg.setContent(msgCount + "");
        msg.setFromType(IMConstants.MSG_FROM_VOICE);
        msg.setMessageType(IMConstants.MSG_TYPE_VOICE_TOTAL_COUNT);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    public int getVoiceMsgCount(long userId) {
        return voiceChatCacheManger.getSessionCount(userId);
    }
}
