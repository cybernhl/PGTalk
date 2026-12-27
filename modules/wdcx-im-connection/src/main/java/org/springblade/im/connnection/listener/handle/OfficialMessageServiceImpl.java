package org.springblade.im.connnection.listener.handle;

import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.announcement.AnnouncementCacheManager;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.enums.AnnouncementType;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.listener.SubscribeMessageService;
import org.springblade.im.connnection.notice.AnnouncementMessage;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 官方公告
 *
 * @author Tyd
 * @date 2021/02/03 9:39
 */
@Slf4j
@Service("officialMessage")
public class OfficialMessageServiceImpl implements SubscribeMessageService {

    @Autowired
    private ClientMapService clientMapService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

	@Autowired
	private EncryptUtil encryptUtil;

	@Autowired
	private ImSocketConfig socketConfig;

	@Autowired
	private AnnouncementCacheManager announcementCacheManager;

    @Override
    public void process(String message) {
        AnnouncementMessage announcementMessage = JSONObject.parseObject(message, AnnouncementMessage.class);
        Integer announcementType = announcementMessage.getAnnouncementType();
        Map<String, Object> lastAnnouncementMessage = lastAnnouncementMessage(announcementType);
        log.info("公告通知：{}", JSONObject.toJSONString(announcementMessage));
        for (Map.Entry<String, SocketIOClient> entry : ClientMapService.clientMap.entrySet()) {
            SocketIOClient client = entry.getValue();
            long userId = clientMapService.getUserId(client);
			int deviceId = clientMapService.getDeviceId(client);
			if (DeviceType.WEB.getValue() == deviceId) {
				continue;
			}
			ImMessage msg;
            if (AnnouncementType.PGTalk官方.getType() == announcementType) {
                msg = officialMessage(userId, announcementMessage, lastAnnouncementMessage, true);
            } else {
                msg = officialMessage(userId, announcementMessage, lastAnnouncementMessage, false);
            }
			if (announcementCacheManager.getAnnouncementSubscriptionStatus(userId, announcementType)) {
				client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
					@Override
					public void onSuccess(String result) {
						log.info("{}收到公告消息", userId);
					}
					@Override
					public void onTimeout() {
						log.info("{}公告推送超时了", userId);
					}
				}, encryptUtil.encrypt(JSONObject.toJSONString(msg), socketConfig.getChatSecretKey()));
			}
        }
    }

    public ImMessage officialMessage(Long userId, AnnouncementMessage announcementMessage, Map<String, Object> lastAnnouncementMessage, boolean isOfficial) {
        ImMessage msg = new ImMessage();
        msg.setMsgId(announcementMessage.getMsgId());
        if (isOfficial) {
            msg.setFromType(IMConstants.MSG_FROM_OFFICIAL);
        } else {
            msg.setFromType(IMConstants.MSG_FROM_ANNOUNCEMENT);
        }
        msg.setFromId(announcementMessage.getFromId());
        msg.setFromName(announcementMessage.getFromName());
        msg.setImageIconUrl(announcementMessage.getImageIconUrl());
        msg.setDestId(userId);
        if (announcementMessage.getIsDelete()) {
            JSONObject jsonObject = new JSONObject();
            if (lastAnnouncementMessage != null) {
                String content = (String) lastAnnouncementMessage.get("content");
                if (StringUtils.isNotBlank(content)) {
                    jsonObject.putAll(JSONObject.parseObject(content));
                }
                jsonObject.put("lastMsgId", lastAnnouncementMessage.get("msg_id"));
            } else {
                jsonObject.put("lastMsgId", 0);
            }
            msg.setContent(jsonObject.toJSONString());
            msg.setMessageType(IMConstants.MESSAGE_TYPE_DELETE_ANNOUNCEMENT);
        } else {
            msg.setContent(announcementMessage.getContent());
            msg.setMessageType(IMConstants.MESSAGE_TYPE_NEW_ANNOUNCEMENT);
        }

        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    private Map<String, Object> lastAnnouncementMessage(int type) {
        List<Map<String, Object>> list = jdbcTemplate.queryForList("select * from im_announcement_message where is_delete = 0 and announcement_type = ? order by id desc limit 1", type);
        if (list.size() > 0) {
            return list.get(0);
        }
        return new HashMap<>();
    }
}
