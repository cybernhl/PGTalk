package org.springblade.im.connnection.service.activity;

import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.service.friend.FriendService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ActivityService {

    @Autowired
    private JdbcTemplate jdbc;

	@Autowired
	private ImSocketConfig imSocketConfig;

	@Autowired
	private EncryptUtil encryptUtil;

    @Autowired
    private FriendService friendService;

    /**
     * 校验活动时间
     *
     * @author Tyd
     * @date 2020/6/9 14:31
     */
    public boolean checkActivityTime(String activityId, Date now) {

        String sql = "SELECT * FROM im_activity_time WHERE activity_id = ?";

        List<Map<String, Object>> activityInfo = jdbc.queryForList(sql, activityId);

        boolean flag = true;

        if (!activityInfo.isEmpty()) {

            for (int i = 0; i < activityInfo.size(); i++) {

                Map<String, Object> map = activityInfo.get(i);

                String startTime = map.get("start_time").toString();

                String endTime = map.get("end_time").toString();

                if (DateUtils.isInTime(startTime + "-" + endTime, now)) {
                    flag = true;
                    break;
                } else {
                    flag = false;
                    continue;
                }
            }
        }

        return flag;
    }


    /**
     * 抽奖公告通知
     *
     * @author Tyd
     * @date 2020/4/11 14:52
     */
    public ImMessage activityNotice(long userId, String content) {
        ImMessage msg = new ImMessage();
        msg.setDestId(userId);
        msg.setFromId(IMConstants.ROBOT_ID);
        msg.setFromName(IMConstants.ROBOT_NAME);
        msg.setContent(content);
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.TO_MESSAGE_TYPE_LOTTERY);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }


    /**
     * 发送离线未读活动公告通知
     *
     * @param userId
     */
    public void sendUnreadActivityNotice(SocketIOClient client, long userId) {
        ImUser user = PGTalkUserCache.getImUser(userId);
        if (!StringUtils.startsWith(user.getMobile(), "+886")) {
            return;
        }
        Date now = new Date();
        Date startTime = DateUtils.getStartTime(now);
        Date endTime = DateUtils.getEndTime(now);
        String sql = "SELECT * FROM im_activity WHERE now() >= start_time AND end_time >= NOW() and status = 1 order by create_time desc LIMIT 1";
        List<Map<String, Object>> noticeInfo = jdbc.queryForList(sql);
        if (!noticeInfo.isEmpty()) {
            boolean flag = false;
            Map<String, Object> map = noticeInfo.get(0);
            String activityId = map.get("id").toString();
            sql = "select count(1) as num from im_activity_record WHERE create_time between DATE_FORMAT(?,'%Y-%m-%d %H:%i:%s') and DATE_FORMAT(?,'%Y-%m-%d %H:%i:%s') and activity_id = ? and user_id = ?";
            Map<String, Object> queryForMap = jdbc.queryForMap(sql, startTime, endTime, activityId, userId);
            if ("0".equals(queryForMap.get("num").toString())) {
                flag = true;
            }
			boolean checkActivityTime = checkActivityTime(activityId, now);
			if (flag && checkActivityTime) {
                log.info("{}推送离线未读抽奖消息中", userId);
                ImMessage message = activityNotice(userId, JSONObject.toJSONString(map));
                client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
                    @Override
                    public void onSuccess(String result) {
                        log.info("{}接收成功, 离线未读抽奖消息推送成功", userId);
                    }
                    @Override
                    public void onTimeout() {
                        log.info("{}离线未读抽奖消息推送超時", userId);
                    }
                }, encryptUtil.encrypt(JSONObject.toJSONString(message), imSocketConfig.getChatSecretKey()));
            }
        }
    }
}

