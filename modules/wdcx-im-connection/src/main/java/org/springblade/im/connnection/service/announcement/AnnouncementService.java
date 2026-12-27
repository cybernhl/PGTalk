package org.springblade.im.connnection.service.announcement;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.announcement.AnnouncementCacheManager;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.enums.AnnouncementType;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.notice.OfflineChatSessionCount;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AnnouncementService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

	@Autowired
	private BladeStringRedis bladeRedis;

	@Autowired
	private ImSocketConfig imSocketConfig;

	@Autowired
	private EncryptUtil encryptUtil;

    @Autowired
    private AnnouncementCacheManager announcementCacheManager;

    /**
     * 公告通知
     *
     * @author Tyd
     * @date 2020/4/11 14:52
     */
    public ImMessage announcementNotice(long userId, String announcement) {
        ImMessage msg = new ImMessage();
        msg.setDestId(userId);
        msg.setFromId(IMConstants.ROBOT_ID);
        msg.setFromName(IMConstants.ROBOT_NAME);
        msg.setContent(announcement);
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.TO_MESSAGE_TYPE_ANNOUNCEMENT);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    public void sendUnreadAnnouncementNotice(SocketIOClient client, long userId) {
        log.info("推送离线未读公告消息中{}", userId);
        String msg = bladeRedis.get(IMConstants.LAST_ANNOUNCEMENT_NOTIFICATION);
        JSONObject object = JSONObject.parseObject(msg);
        if (StringUtils.isNotBlank(msg)) {
            String value = StringUtils.defaultString(bladeRedis.get("LastReadAnnounce:" + userId), "0");
            long readAnnounceId = Long.parseLong(value);
            long lastAnnounceId = object.getLong("id");
            if (lastAnnounceId != readAnnounceId) {
                ImMessage noticeMessage = announcementNotice(userId,msg);
                noticeMessage.setSendTime(System.currentTimeMillis());
                client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
                    @Override
                    public void onSuccess(String result) {
                        log.info("{}接收成功, 离线未读公告消息推送成功", userId);
						bladeRedis.setEx("LastReadAnnounce:" + userId, String.valueOf(lastAnnounceId), TimeUnit.HOURS.toSeconds(24));
                    }
                    @Override
                    public void onTimeout() {
                        log.info("{}离线未读公告消息推送超時", userId);
                    }
                }, encryptUtil.encrypt(JSONObject.toJSONString(noticeMessage), imSocketConfig.getChatSecretKey()));
            }
        }

    }

    /**
     * 获取未读公告数量
     *
     * @author Tyd
     * @date 2020/4/11 19:05
     */
    public List<Map<String, Object>> getUnreadAnnouncementNum(long userId) {
        List<Map<String, Object>> list = jdbcTemplate.queryForList("select publish_time from im_announcement_read where user_id = ?", new Object[]{userId});
        if (list.size() > 0) {
            Map<String, Object> map = list.get(0);
            String publishTime = Func.toStr(map.get("publish_time"));
            String sql = "SELECT a.type, COUNT(*) AS num\n" +
                    "        FROM (SELECT n.id,\n" +
                    "                     n.type,\n" +
                    "                     IF(send_time <= ?, 1, n.id IN (SELECT `notice_id` FROM `im_notice_user` WHERE `user_id` = ?)) AS read_flag\n" +
                    "              FROM `im_announcement` n\n" +
                    "              WHERE n.publish_flag = 1\n" +
                    "                and n.is_official = 0\n" +
                    "                and n.status = 1) a\n" +
                    "        WHERE a.read_flag = 0\n" +
                    "          and a.type is not null\n" +
                    "        GROUP BY a.type\n" +
                    "        HAVING num > 0";
            return jdbcTemplate.queryForList(sql, publishTime, userId);
        }
        return Lists.newArrayList();
    }

    /**
     * 发送未读公告数量通知
     *
     * @param userId
     */
    public void sendUnreadAnnouncementCountNotice(SocketIOClient client, long userId) {
        log.info("{}推送公告计数消息中", userId);
        List<Map<String, Object>> unreadAnnouncementNum = getUnreadAnnouncementNum(userId);
        if (unreadAnnouncementNum.size() > 0) {
            Map<String, Object> content = Maps.newHashMap();
            content.put("unreadAnnouncementNum", unreadAnnouncementNum);
            ImMessage noticeMessage = new ImMessage();
            noticeMessage.setFromId(userId);
            noticeMessage.setDestId(userId);
            noticeMessage.setContent(JSONObject.toJSONString(content));
            noticeMessage.setMessageType(IMConstants.TO_MESSAGE_TYPE_ANNOUNCEMENT_HISTORY);
            noticeMessage.setFromType(IMConstants.MSG_FROM_SYS);
            noticeMessage.setMsgId(StringUtil.randomUUID());
            noticeMessage.setSendTime(System.currentTimeMillis());
            client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
                @Override
                public void onSuccess(String result) {
                    log.info("{}推送公告计数消息推送成功:{}", userId, JSON.toJSONString(noticeMessage));
                }

                @Override
                public void onTimeout() {
                    log.info("{}公告计数消息推送超時", userId);
                }
            }, encryptUtil.encrypt(JSONObject.toJSONString(noticeMessage), imSocketConfig.getChatSecretKey()));
        }
    }

	/**
	 * 獲取公告訂閱狀態
	 * @param userId
	 * @param type
	 * @return
	 */
	public boolean getAnnouncementSubscriptionStatus(Long userId, int type) {
		String sql = "select IFNULL(mute, 0) from im_announcement_mute where user_id = ? and announcement_type = ?";
		List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, userId, type);
		if (list.size() == 0) {
			return false;
		}
		int mute = Func.toInt(list.get(0).getOrDefault("mute", 0));
		return mute == 1;
	}

    /**
     * PG官方消息
     * @param userId
     * @return
     */
    public OfflineChatSessionCount addOfficialSession(long userId) {
        int announcementType = AnnouncementType.PGTalk官方.getType();
        if (!announcementCacheManager.getAnnouncementSubscriptionStatus(userId, announcementType)) {
            return null;
        }
        Integer msgCount = getCount(userId, announcementType);
        if (msgCount > 0) {
            ImMessage message = officialMessage(userId, announcementType);
            String newMsg = JSONObject.toJSONString(message);
            return new OfflineChatSessionCount(IMConstants.OFFICIAL_ID, IMConstants.MSG_FROM_OFFICIAL, msgCount, StringUtils.isNotBlank(newMsg) ? newMsg : "");
        }
        return null;
    }

    /**
     * PG公告消息
     * @param userId
     * @return
     */
    public List<OfflineChatSessionCount> addAnnouncementSession(long userId) {
        List<OfflineChatSessionCount> msgList = new ArrayList<>();
        Map<String, String> allLastAnnouncementMsg = announcementCacheManager.getAllLastAnnouncementMsg(userId);
        if (allLastAnnouncementMsg.isEmpty()) {
            List<Map<String, Object>> list = jdbcTemplate.queryForList("SELECT announcement_type, msg_id FROM im_announcement_message " +
                    "WHERE announcement_id IN ( SELECT max( announcement_id ) AS announcement_id FROM im_announcement_message WHERE is_delete = 0 AND from_type = ? GROUP BY announcement_type ) and is_delete = 0 AND from_type = ?", IMConstants.MSG_FROM_ANNOUNCEMENT, IMConstants.MSG_FROM_ANNOUNCEMENT);
            for (Map<String, Object> map : list) {
                int announcementType = Func.toInt(map.get("announcement_type"));
                String msgId = Func.toStr(map.get("msg_id"));
                announcementCacheManager.addLastAnnouncementMsg(userId, announcementType, msgId);
            }
            return new ArrayList<>();
        } else {
            allLastAnnouncementMsg.putIfAbsent(AnnouncementType.PGTV公告.getType() + "", "");
            for (Map.Entry<String, String> entry : allLastAnnouncementMsg.entrySet()) {
                int announcementType = Func.toInt(entry.getKey());
                String msgId = entry.getValue();
                if (!announcementCacheManager.getAnnouncementSubscriptionStatus(userId, announcementType)) {
                    continue;
                }
                Integer msgCount;
                if (Func.isNotBlank(msgId)) {
                    List<Map<String,Object>> list = jdbcTemplate.queryForList("select id from im_announcement_message where msg_id = ? and announcement_type = ? order by id desc limit 1", new Object[]{msgId, announcementType});
                    if (list.size() == 0) {
                        continue;
                    }
                    String id = Func.toStr(list.get(0).get("id"));
                    msgCount = jdbcTemplate.queryForObject("select count(1) from im_announcement_message where id > ? and announcement_type = ? and is_delete = 0 AND from_type = 9", new Object[]{id, announcementType}, Integer.class);
                } else {
                    msgCount = getCount(userId, announcementType);
                }
                if (msgCount != null && msgCount > 0) {
                    msgList.add(wrapAnnouncementMessage(userId, announcementType, msgCount));
                }
            }
        }
        if (msgList.size() > 0) {
            return msgList;
        }
        return new ArrayList<>();
    }

    private OfflineChatSessionCount wrapAnnouncementMessage(long userId, int announcementType, int count) {
        ImMessage message = officialMessage(userId, announcementType);
        String newMsg = JSONObject.toJSONString(message);
        return new OfflineChatSessionCount(chooseUser(announcementType), IMConstants.MSG_FROM_ANNOUNCEMENT, count, StringUtils.isNotBlank(newMsg) ? newMsg : "");
    }

    private long chooseUser(int type) {
        switch (type) {
            case 0:
                return IMConstants.SYSTEM_ANNOUNCEMENT_ID;
            case 1:
                return IMConstants.BUSINESS_ANNOUNCEMENT_ID;
            case 2:
                return IMConstants.NEWS_ANNOUNCEMENT_ID;
            case 3:
                return IMConstants.HOT_NEWS_ANNOUNCEMENT_ID;
            default:
                return IMConstants.OFFICIAL_ID;
        }
    }


    private Integer getCount(long userId, int announcementType) {
        String lastMsg;
        if (AnnouncementType.PGTalk官方.getType() == announcementType) {
            lastMsg = announcementCacheManager.getLastMsg(userId);
        } else {
            lastMsg = announcementCacheManager.getLastAnnouncementMsg(userId, announcementType);
        }
        if (Func.isNotBlank(lastMsg)) {
            List<Map<String,Object>> list= jdbcTemplate.queryForList("select id from im_announcement_message where announcement_type = " + announcementType + " and msg_id = '" + lastMsg + "' order by id desc limit 1");
            if (list.size() > 0) {
                Map<String,Object> map = list.get(0);
                Long id = (Long) map.get("id");
                Integer count = jdbcTemplate.queryForObject("select count(1) from im_announcement_message where id > " + id + " and is_delete = 0 and announcement_type = " + announcementType, Integer.class);
                if (count == null) {
                    return 0;
                }
                return count;
            }
            return 0;
        } else {
            try {
                Long id = jdbcTemplate.queryForObject("select id from im_announcement_message where is_delete = 0 and announcement_type = " + announcementType + " order by id desc limit 1",Long.class);
                if (id != null && id > 0) {
                    return 1;
                }
                return 0;
            } catch (Exception e) {
                return 0;
            }
        }
    }

    private ImMessage officialMessage(Long userId, int type) {
        List<Map<String, Object>> list = jdbcTemplate.queryForList("select * from im_announcement_message where is_delete = 0 and announcement_type = ? order by id desc limit 1", type);
        if (list.size() > 0) {
            Map<String, Object> announcementMessage = list.get(0);
            ImMessage msg = new ImMessage();
            msg.setMsgId((String) announcementMessage.get("msg_id"));
            if (AnnouncementType.isOfficial(type)) {
                msg.setFromType(IMConstants.MSG_FROM_OFFICIAL);
            } else {
                msg.setFromType(IMConstants.MSG_FROM_ANNOUNCEMENT);
            }
            msg.setFromId((Long) announcementMessage.get("from_id"));
            msg.setFromName((String) announcementMessage.get("from_name"));
            msg.setImageIconUrl((String) announcementMessage.get("image_icon_url"));
            msg.setDestId(userId);
            msg.setContent((String) announcementMessage.get("content"));
            msg.setMessageType(IMConstants.MESSAGE_TYPE_NEW_ANNOUNCEMENT);
            msg.setSendTime(Func.toLong(announcementMessage.getOrDefault("send_time", System.currentTimeMillis())));
            return msg;
        }
        return null;
    }
}

