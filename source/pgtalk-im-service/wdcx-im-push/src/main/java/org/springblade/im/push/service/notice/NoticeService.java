package org.springblade.im.push.service.notice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.enums.AnnouncementType;
import org.springblade.im.push.service.push.IPushService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 通知服务
 */
@Slf4j
@Component
public class NoticeService {

    @Value("${airship.enable}")
    private boolean enableAirShip;
    @Value("${aliyun.enable}")
    private boolean enableAliYun;
    @Value("${pushserver.enable}")
    private boolean enablePushServer;

    @Autowired
    private IPushService googlePushService;
    @Autowired
    private IPushService airShipPushService;
    @Autowired
    private IPushService jiGuangPushService;
    @Autowired
    private IPushService aliYunPushService;
    @Autowired
    private IPushService pushServerPushService;

    public void pushUserMessage(Long userId, ImMessage message, Map<String, String> custom, Integer device) {
        try {
            JSONObject alert = getAlert(message, custom);
            if (Objects.isNull(alert) || alert.isEmpty()) {
                return;
            }
            Map<String, String> params = JSONObject.parseObject(alert.toJSONString(), Map.class);
            List<String> offlineUser = new ArrayList<>();
            if (custom.containsKey("offlineUser")) {
                String user = custom.get("offlineUser");
                offlineUser = JSONObject.parseArray(user, String.class);
            } else {
                offlineUser.add(userId.toString());
            }
            if (offlineUser.isEmpty() || offlineUser.size() == 0) {
                return;
            }
            List<String> list = googlePushService.pushNotice(offlineUser, message, params);
            if (list.size() > 0) {
                if (enableAirShip) {
                    list = airShipPushService.pushNotice(list, message, params);
                    if (list.size() == 0) {
                        return;
                    }
                }
                if (enableAliYun) {
                    list = aliYunPushService.pushNotice(list, message, params);
                    if (list.size() == 0) {
                        return;
                    }
                }
                if (enablePushServer) {
                    list = pushServerPushService.pushNotice(list, message, params);
                    if (list.size() == 0) {
                        return;
                    }
                }
                if (list.size() > 0) {
                    jiGuangPushService.pushNotice(list, message, params);
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private String getMessageShowText(ImMessage message) {
        Integer msgType = message.getMessageType();
        String fromName = IMConstants.MSG_FROM_GROUP == message.getFromType() ? message.getFromName().concat(":") : "";
        String showText = "";
        try {
            switch (msgType) {
                case IMConstants.MSG_TYPE_IMG:
                    showText = fromName + "[圖片]";
                    break;
                case IMConstants.MSG_TYPE_FILE:
                    showText = fromName + "[檔案]";
                    break;
                case IMConstants.MSG_TYPE_VOICE:
                    showText = fromName + "[語音]";
                    break;
                case IMConstants.MSG_TYPE_RED_PACKET:
                    showText = fromName + "[紅包]";
                    break;
                case IMConstants.MSG_TYPE_TRANSFER:
                    showText = fromName + "[收付]";
                    break;
                case IMConstants.MSG_TYPE_RECEIVE_RED_NOTICE:
                    showText = fromName + "[領取了您的紅包]";
                    break;
                case IMConstants.MSG_TYPE_TRANSFER_REC:
                    showText = fromName + "[已收錢]";
                    break;
                case IMConstants.MSG_TYPE_TRANSFER_BACK:
                    showText = fromName + "[收付退回]";
                    break;
                case IMConstants.MSG_TYPE_REDPACKET_BACK:
                    showText = fromName + "[紅包退回]";
                    break;
                case IMConstants.MSG_TYPE_SEND_CARD:
                    showText = fromName + "[名片]";
                    break;
                case IMConstants.MSG_TYPE_SEND_LOCATION:
                    showText = fromName + "[位置]";
                    break;
                case IMConstants.MSG_TYPE_SEND_VIDEO:
                    showText = fromName + "[影片]";
                    break;
                case IMConstants.MSG_TYPE_HEARTBEAT:
                    showText = fromName + "[閱後即焚]";
                    break;
                case IMConstants.MSG_TYPE_EMOJI_YUN: {
                    log.info("message:{}", message);
                    log.info("content:{}", message.getContent());
                    Map<String, Object> content = JSON.parseObject(message.getContent(), Map.class);
                    String contentMsgType = content.get("msgType") != null ? (content.getOrDefault("msgType", "").toString()) : "";
                    if ((contentMsgType.compareToIgnoreCase("webtype") == 0) || (contentMsgType.compareToIgnoreCase("facetype") == 0)) {
                        showText = fromName + "[貼圖]";
                    } else {
                        showText = fromName + "您有一則新的訊息";
                    }
                    break;
                }
                case IMConstants.MSG_TYPE_RECHARGE_MONEY:
                case IMConstants.MSG_TYPE_REC_MONEY:
                case IMConstants.MSG_TYPE_CONSUME_NOTICE:
                case IMConstants.MSG_TYPE_VOICE_RECEIVE:
                case IMConstants.MSG_TYPE_VOICE_PAYMENT:
				case IMConstants.MSG_TYPE_CREDIT_CARD_CONSUMER:
				case IMConstants.MSG_TYPE_DELIVERY_CONSUMER:
                case IMConstants.MSG_TYPE_MOVIE_CONSUMER:
                    showText = fromName + "[收付提醒]";
                    break;
                case IMConstants.MSG_TYPE_AA_RECEIVE:
                    showText = fromName + "[AA收付]";
                    break;
                case IMConstants.MESSAGE_PUBLIC_ARTICLE:
                    showText = fromName + "[圖文消息]";
                    break;
                case IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST:
                    showText = fromName + "[語音通話]";
                    break;
                case IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST:
                    showText = fromName + "[視頻通話]";
                    break;
                case IMConstants.AUDIO_VIDEO_START:
                    showText = fromName + "[多人語音通話]";
                    break;
                case IMConstants.AUDIO_VIDEO_164:
                    showText = fromName + "[多人視頻通話]";
                    break;
                case IMConstants.AUDIO_VIDEO_166:
                    showText = fromName + "[多人通話結束]";
                    break;
                case IMConstants.MSG_TYPE_FRIEND_REQ:
                    showText = "[請求添加您為好友]";
                    break;
                case IMConstants.MSG_TYPE_INVITE_GROUP:
                    showText = "[您被邀請加入群組]";
                    break;
                case IMConstants.NOTICE_OF_GROUP_OUT:
                    showText = "[您已被踢出群組]";
                    break;
                case IMConstants.MSG_TYPE_GROUP_TRANS_ME:
                    showText = "[您有一則群組轉讓訊息]";
                    break;
                case IMConstants.MSG_TYPE_GROUP_TRANS_AGREE:
                    showText = "[群組轉讓成功]";
                    break;
                case IMConstants.MSG_TYPE_GROUP_TRANS_UNAGREE:
                    showText = "[對方拒絕群組轉讓]";
                    break;
                case IMConstants.MESSAGE_GROUP_ADD_APPLY:
                    showText = "[加群申請]";
                    break;
                case IMConstants.NOTICE_OF_GROUP_REQUEST_YES:
                    showText = "[同意加群]";
                    break;
                case IMConstants.NOTICE_OF_GROUP_REQUEST_NO:
                    showText = "[拒絕加群]";
                    break;
                case IMConstants.MESSAGE_GROUP_QRCODE_YAOQING:
                    showText = "[邀請加群]";
                    break;
                case IMConstants.MSG_TYPE_RED_FINISHED:
                    showText = "[紅包被搶光]";
                    break;
                case IMConstants.MSG_TYPE_REAL_AUTH:
                    showText = "[身分驗證]";
                    break;
                case IMConstants.MSG_TYPE_BANK_CARD:
                    showText = "[銀行卡驗證]";
                    break;
                case IMConstants.MSG_TYPE_GROUP_DISMISS:
                    showText = "[群組解散]";
                    break;
                case IMConstants.MSG_TYPE_APPLY_USER_JOIN_GROUP_SUCCESS_NOTICE:
                    showText = "[您已加入群組]";
                    break;
                case IMConstants.MSG_TYPE_LIVE_OPEN_ROOM:
                    JSONObject openNotice = JSON.parseObject(message.getContent());
                    showText = openNotice.getString("noticeContent");
                    break;
                case IMConstants.MSG_TYPE_CALL_TAXI_STATUS:
                case IMConstants.MSG_TYPE_DELIVERY_STATUS:
                    showText = "[訂單狀態變更]";
                    break;
                case IMConstants.MESSAGE_TYPE_NEW_ANNOUNCEMENT:
                    JSONObject content = JSON.parseObject(message.getContent());
                    showText = content.getString("title");
                    break;
                default:
                    showText = "您有一則新的訊息";
                    break;
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return showText;
    }

    private String getTitleShowText(ImMessage message, Map<String, String> custom) {
        int fromType = Integer.parseInt(custom.getOrDefault("fromType", "0"));
        if (fromType == IMConstants.MSG_FROM_P2P || fromType == IMConstants.MSG_FROM_ANNOUNCEMENT) {
            log.info("标题==={}", message.getFromName());
            return message.getFromName();
        } else if (fromType == IMConstants.MSG_FROM_GROUP) {
            String groupName = custom.getOrDefault("groupName", "");
            log.info("群组==={}", groupName);
            return groupName;
        } else if (fromType == IMConstants.MSG_FROM_VOICE) {
            log.info("聲聊訊息");
            return "聲聊訊息";
        } else if (fromType == IMConstants.MSG_FROM_OFFICIAL) {
            return "PGTalk官方";
        } else {
            Integer msgType = message.getMessageType();
            switch (msgType) {
                case IMConstants.MSG_TYPE_GROUP_TRANS_ME:
                case IMConstants.MSG_TYPE_GROUP_TRANS_AGREE:
                case IMConstants.MSG_TYPE_GROUP_TRANS_UNAGREE:
                case IMConstants.MSG_TYPE_INVITE_GROUP:
                case IMConstants.NOTICE_OF_GROUP_OUT:
                case IMConstants.MESSAGE_GROUP_ADD_APPLY:
                case IMConstants.NOTICE_OF_GROUP_REQUEST_YES:
                case IMConstants.NOTICE_OF_GROUP_REQUEST_NO:
                    return "群通知";
                case IMConstants.MSG_TYPE_CONSUME_NOTICE:
                case IMConstants.MSG_TYPE_RECHARGE_MONEY:
                case IMConstants.MSG_TYPE_REC_MONEY:
                case IMConstants.MSG_TYPE_VOICE_RECEIVE:
                case IMConstants.MSG_TYPE_VOICE_PAYMENT:
                    return "收付憑證";
                case IMConstants.MSG_TYPE_FRIEND_REQ:
                    return "新朋友";
                case IMConstants.MSG_TYPE_LIVE_OPEN_ROOM:
                    return message.getFromName();
                case IMConstants.MSG_TYPE_DELIVERY_CONSUMER:
                case IMConstants.MSG_TYPE_DELIVERY_STATUS:
                    return "必達外送";
                case IMConstants.MSG_TYPE_MOVIE_CONSUMER:
                    return "PGMovie";
                case IMConstants.MSG_TYPE_CALL_TAXI_STATUS:
                    return "叫車專區";
                default:
                    return "系統通知";
            }
        }
    }

    private JSONObject getAlert(ImMessage message, Map<String, String> custom) {
        JSONObject alert = new JSONObject();
        try {
            String msgText = getMessageShowText(message);
            if (StringUtils.isEmpty(msgText)) {
                return null;
            }
            String title = getTitleShowText(message, custom);
            alert.put("title", title);
            alert.put("body", msgText);
            alert.put("msgId", message.getMsgId());
            alert.put("imageIconUrl", message.getImageIconUrl());
            alert.put("messageType", String.valueOf(message.getMessageType()));
            alert.put("fromType", String.valueOf(message.getFromType()));
            alert.put("userId", String.valueOf(message.getFromId()));
            alert.put("destId", String.valueOf(message.getDestId()));
            alert.put("sendTime", String.valueOf(message.getSendTime()));
            alert.put("isChina", StringUtils.isBlank(custom.get("isChina")) ? "true" : custom.get("isChina"));
            if (message.getMessageType() == IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST
                    || message.getMessageType() == IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST
                    || message.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST
                    || message.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_VIDEO_REQUEST) {
                alert.put("content", message.getContent());
            }
			if (IMConstants.MESSAGE_TYPE_NEW_ANNOUNCEMENT == message.getMessageType()) {
				JSONObject jsonObject = JSON.parseObject(message.getContent());
				Kv content = Kv.create()
					.set("isUrl", jsonObject.getIntValue("isUrl"))
					.set("outerLink", jsonObject.getString("outerLink"))
					.set("announcementId", jsonObject.getString("announcementId"))
					.set("jumpType", jsonObject.getString("jumpType"))
					.set("carryToken", jsonObject.getString("carryToken"));
				alert.put("content", Func.toJson(content));
			}
			if (IMConstants.MSG_TYPE_LIVE_OPEN_ROOM == message.getMessageType()){
                JSONObject jsonObject = JSON.parseObject(message.getContent());
                Kv content = Kv.create()
                        .set("anchorId",jsonObject.getLongValue("anchorId"))
                        .set("recordId",jsonObject.getLongValue("recordId"));
                alert.put("content", Func.toJson(content));
            }
            log.info("通知内容======={}", alert);
        } catch (Exception e) {
            log.error("getAlert: {}", e.getMessage());
            return null;
        }
        return alert;
    }

}
