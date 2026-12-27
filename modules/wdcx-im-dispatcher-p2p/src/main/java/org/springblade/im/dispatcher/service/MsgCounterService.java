package org.springblade.im.dispatcher.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.push.common.SingleMsgCounter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Tyd
 */
@Slf4j
@Service
public class MsgCounterService implements SingleMsgCounter {

    @Autowired
    private MsgManager msgManager;

    /**
     * 云存储消息，计数器计算
     *
     * @param message 消息
     * @param userId  用户id
     */
    @Override
    public void saveMsgCounter(ImMessage message, long userId, boolean isOnline) {
        log.info("用户：{},在线状态:{},云存储计数===={}", userId, isOnline, JSONObject.toJSONString(message));
        if (!isOnline && !MessageUtils.saveOfflineMessageType(message.getMessageType())) {
            log.info("{}======================离线消息不存储该消息======================{}", userId, message.getMessageType());
            return;
        }
        if (message.getMessageType() == IMConstants.MSG_TYPE_REBACK) {
            // 刷新撤回數據
            updateReBack(message, userId, isOnline);
            return;
        }
        Long fromId = message.getFromId();
        if (message.getMessageType() == IMConstants.MSG_TYPE_READED && !isOnline) {
            log.info("用戶：{}, 收到{}已讀消息時已不在線, 存储已读消息队列", userId, fromId);
            String content = message.getContent();
            List<JSONObject> list = JSONObject.parseArray(content, JSONObject.class);
            List<String> msgIds = list.parallelStream().map(jsonObject -> jsonObject.getString("id")).collect(Collectors.toList());
            msgManager.addOfflineReadMsg(userId, fromId, msgIds);
            return;
        }
        // 如果是自己給自己發的加好友成功消息 則存對方的ID
        if (IMConstants.MSG_TYPE_FRIEND_APPLY_PASS_NOTICE == message.getMessageType() && fromId == userId) {
            fromId = message.getDestId();
        }
        String sessionObj = fromId + "-" + message.getFromType();
        // 计入统计的消息类型检测，并更新最后一条未读消息
        if (MessageUtils.saveCountMessageType(message.getMessageType())) {
            if (!isOnline) {
                msgManager.incrBySessionCount(userId, sessionObj);
            } else {
                msgManager.incrOnlineCount(userId, sessionObj);
            }
            String sessionDialog = RedisConstant.getSessionsMsgKey(userId, sessionObj);
            msgManager.updateNewMsg(sessionDialog, JSONObject.toJSONString(message));
        }
    }

    private void updateReBack(ImMessage message, long userId, boolean isOnline) {
        String sessionObj = message.getFromId() + "-" + message.getFromType();
        String sessionDialog = RedisConstant.getSessionsMsgKey(userId, sessionObj);
        String msg = JSONObject.toJSONString(message);
        msgManager.updateNewMsg(sessionDialog, msg);
        if (!isOnline) {
            msgManager.addOfflineReBackMsg(userId, msg);
        }
    }

    public static void main(String[] args) {
        String content = "[{\"id\":\"d0cb2ecf-3b13-461a-8b16-0c7968f069a2\"},{\"id\":\"d2ede138-818a-40f5-926e-1327add795aa\"},{\"id\":\"cb5823b4-9947-46a4-bf5c-c87b842c7b1d\"}]";
        JSONArray jsonArray = JSONObject.parseArray(content);
        for (int i = 0 ;i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            String msgId = jsonObject.getString("id");
            System.out.println(msgId);
        }
    }
}
