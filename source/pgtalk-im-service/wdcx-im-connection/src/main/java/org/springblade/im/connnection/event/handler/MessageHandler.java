package org.springblade.im.connnection.event.handler;

import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.AckRequest;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.friend.model.FriendEnum;
import org.springblade.common.im.cache.voice.GroupMemberVoiceCacheManager;
import org.springblade.common.im.cache.voice.model.GroupVoiceMemberInfo;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.mq.ProducerManger;
import org.springblade.im.connnection.service.chat.ChatService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;

/**
 * @author Tyd
 * @date 2020/08/03 9:29
 */
@Component
@Slf4j
public class MessageHandler {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ProducerManger producerManger;

	@Autowired
	private EncryptUtil encryptUtil;

	@Autowired
	private ImSocketConfig imSocketConfig;

    @Autowired
    private GroupMemberVoiceCacheManager groupMemberVoiceCacheManager;

	/**
     * 客户端事件
     *
     * @param client     　客户端信息
     * @param ackRequest 请求信息
     * @param data       　客户端发送数据
     */
    public void onEventChat(SocketIOClient client, AckRequest ackRequest, ImMessage data) {
        if (data.getMessageType() == IMConstants.MESSAGE_OFFLINE_GET_LIST) {
            HashMap<String, Object> ackMap = new HashMap<>();
            ackMap.put("info", data.getMsgId());
            ackMap.put("messages", chatService.getSessionMessagePacket(data.getFromId(), data.getDestId(), data.getFromType()));
            ackRequest.sendAckData(R.data(1, ackMap, "success"));
        } else if (data.getMessageType() == IMConstants.MESSAGE_OFFLINE_GET_YES) {
            ackRequest.sendAckData(R.data(1, Kv.create().set("info", data.getMsgId()), "success"));
            chatService.updateSessionMessage(data.getFromId(), data.getDestId(), data.getFromType(), data.getContent());
        } else if (data.getMessageType() == IMConstants.MESSAGE_OFFLINE_GET) {
            ackRequest.sendAckData(R.data(1, Kv.create().set("info", data.getMsgId()), "success"));
            chatService.pushOfflineSession(client, data.getFromId(), data.getDestId(), data.getFromType(),data.getDevType());
        } else if (data.getMessageType() == IMConstants.MSG_TYPE_NOT_YET_GROUP_VOICE_MEMBER_LIST) {
            List<GroupVoiceMemberInfo> groupVoiceMemberList = groupMemberVoiceCacheManager.getGroupVoiceMemberList(data.getDestId());
            log.info("用戶：{}拉取群組：{}成員通話信息======{}", data.getFromId(), data.getDestId(), Func.toJson(groupVoiceMemberList));
            ackRequest.sendAckData(R.data(1, Kv.create().set("info", data.getMsgId()).set("groupMembers", groupVoiceMemberList), "success"));
        } else {
            log.info("收到信息。。{}", data);
            if (Func.isEmpty(data.getDestId())) {
                log.error("====接收到来自{}异常消息,消息类型:{},消息接收方不存在===", data.getFromId(), data.getMessageType());
                ackRequest.sendAckData(R.data(-1, Kv.create().set("info", "发送失败"), "发送失败"));
                return;
            }
            // 同步消息
            if (data.getMessageType() == IMConstants.ONLINE_SYNC_MESSAGE_CONFIRM || data.getMessageType() == IMConstants.OFFLINE_SYNC_MESSAGE_CONFIRM) {
                producerManger.sendSyncConfirmMsg(data);
                ackRequest.sendAckData(R.data(1, Kv.create().set("info", data.getMsgId()), "success"));
                return;
            }
            FriendEnum friendEnum = chatService.messageSendCheck(data);
            if (FriendEnum.NO_FRIEND == friendEnum) {
                log.info("已经不是好友，或不在群组，发送失败,fromId:{},userId:{}", data.getFromId(), data.getDestId());
                ackRequest.sendAckData(R.data(-1, Kv.create().set("info", "发送失败"), "发送失败"));
                return;
            }
			if (FriendEnum.BLACKLISTED == friendEnum) {
				log.info("拉入黑名单，发送失败，fromId:{},userId:{}", data.getFromId(), data.getDestId());
				ackRequest.sendAckData(R.fail(2, "拉入黑名单，发送失败"));
				if (data.getMessageType() == IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST || data.getMessageType() == IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST) {
					sendVoiceBusyMessage(client,data);
				}
				return;
			}
            ackRequest.sendAckData(R.data(1, Kv.create().set("info", data.getMsgId()), "success"));
            long currentTime = System.currentTimeMillis();
            data.setSendTime(currentTime);
            data.setReceiveTime(currentTime);
            if (data.getMessageType() == IMConstants.MSG_TYPE_READED) {
                producerManger.sendReadMsgToCloud(data.getFromId(),data);
            } else {
                chatService.saveCloudMessage(data);
            }
            log.info("回复ack=。。{}", data.getMsgId());
            chatService.handleLocalServerRecMessage(data, friendEnum);

        }
    }

    public void onEventChatForward(AckRequest ackRequest, ImMessage data) {
        log.info("收到信息。。{}", data);
        FriendEnum friendEnum = chatService.messageSendCheck(data);
        if (FriendEnum.NO_FRIEND == friendEnum) {
            log.info("已经不是好友，或不在群组，发送失败,fromId:{},userId:{}", data.getFromId(), data.getDestId());
            ackRequest.sendAckData(R.data(-1, Kv.create().set("info", "发送失败"), "发送失败"));
            return;
        }
        ackRequest.sendAckData(R.data(1, Kv.create().set("info", data.getMsgId()), "success"));
        long currentTime = System.currentTimeMillis();
        data.setSendTime(currentTime);
        data.setReceiveTime(currentTime);
        chatService.saveCloudMessage(data);
        log.info("回复ack=。。{}", data.getMsgId());
        chatService.handleLocalServerRecMessage(data, friendEnum);
    }

	private void sendVoiceBusyMessage(SocketIOClient client, ImMessage data) {
		ImMessage message = voiceBusyMessage(data);
		message.setMessageType(IMConstants.VOICE_BUSY);
		client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
			@Override
			public void onSuccess(String result) {
				log.info("收到语音忙碌消息：{}", result);
				if (StringUtils.isNotBlank(result)) {
					log.info("客户端收到通知:{}", result);
				}
			}
			@Override
			public void onTimeout() {
				log.info("发送");
			}
		}, encryptUtil.encrypt(JSONObject.toJSONString(message), imSocketConfig.getChatSecretKey()));
	}

	private ImMessage voiceBusyMessage(ImMessage msg) {
		msg.setMsgId(StringUtil.randomUUID());
		msg.setMessageType(IMConstants.VOICE_BUSY);
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}
}
