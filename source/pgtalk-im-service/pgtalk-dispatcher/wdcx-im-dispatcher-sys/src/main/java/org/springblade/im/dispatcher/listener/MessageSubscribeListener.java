package org.springblade.im.dispatcher.listener;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.enums.AnnouncementType;
import org.springblade.im.dispatcher.entity.AnnouncementMessage;
import org.springblade.im.dispatcher.service.PushService;
import org.springblade.im.push.producer.ProducerManger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author Tyd
 * @date 2020/08/03 13:15
 */
@Slf4j
@Component
public class MessageSubscribeListener implements MessageListener {

	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private JdbcTemplate jdbcTemplate;
	@Autowired
	private PushService pushService;
	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Override
	public void onMessage(Message message, byte[] bytes) {
		log.info("订阅消息: {}", message);
		String body = new String(message.getBody());
		String channel = new String(message.getChannel());
		log.info("channel: {}, message: {}", channel, body);
		if (channel.equals(IMConstants.CHANNEL_ANNOUNCEMENT_MESSAGE)) {
			AnnouncementMessage announcementMessage = JSONObject.parseObject(body, AnnouncementMessage.class);
			if (announcementMessage.getIsDelete()) {
				return;
			}
			if (announcementDeduplication(announcementMessage)) {
				log.error("announcementMessage重复了, {}", announcementMessage);
				return;
			}
			sendPushNotice(announcementMessage);
		}
	}

	private Map<String, Object> lastAnnouncementMessage(int announcementType) {
		List<Map<String, Object>> list = jdbcTemplate.queryForList("select * from im_announcement_message where is_delete = 0 and announcement_type = ? order by id desc LIMIT 1", announcementType);
		if (list.size() > 0) {
			return list.get(0);
		}
		return new HashMap<>();
	}

	public void sendPushNotice(AnnouncementMessage announcementMessage) {
		Integer announcementType = announcementMessage.getAnnouncementType();
		List<Long> userIdList = jdbcTemplate.queryForList("select u.id from im_user u\n" +
				"LEFT JOIN im_announcement_mute m on m.user_id = u.id and m.announcement_type = ? \n" +
				"where status = 1 and isdelete = 0 and isOnline = 0 and last_login_time > 0 and m.mute = 1", new Object[]{announcementType}, Long.class);
		Map<String, Object> lastAnnouncementMessage = lastAnnouncementMessage(announcementType);
		boolean isOfficial = AnnouncementType.isOfficial(announcementType);
		ImMessage data = officialMessage(0L, announcementMessage, lastAnnouncementMessage, isOfficial);
		Map<String, String> custom = pushService.getPushCustom(data);
		custom.put("offlineUser", JSONObject.toJSONString(userIdList));
		log.info("开始推送通知：{}", JSONObject.toJSONString(announcementMessage));
		producerManger.sendNotice(0L, data, custom);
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

	/**
	 * 消息去重
	 *
	 * @author Tyd
	 * @date 2020/6/23 17:23
	 */
	public boolean announcementDeduplication(AnnouncementMessage announcementMessage) {
		boolean success = false;
		try {
			String msgKey = "announcement_lock:" + announcementMessage.getMsgId() + "";
			success = bladeStringRedis.getValueOps().setIfAbsent(msgKey, JSONObject.toJSONString(announcementMessage), 5L, TimeUnit.SECONDS);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		return !success;
	}
}
