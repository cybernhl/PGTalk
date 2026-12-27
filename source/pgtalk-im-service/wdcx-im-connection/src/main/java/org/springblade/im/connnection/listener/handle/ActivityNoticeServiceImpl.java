package org.springblade.im.connnection.listener.handle;

import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.listener.SubscribeMessageService;
import org.springblade.im.connnection.service.activity.ActivityService;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 抽獎活動通知
 *
 * @author Tyd
 * @date 2021/02/03 9:37
 */
@Slf4j
@Service("lotteryActivityNotice")
public class ActivityNoticeServiceImpl implements SubscribeMessageService {

    @Autowired
    private ClientMapService clientMapService;

	@Autowired
	private EncryptUtil encryptUtil;

	@Autowired
	private ImSocketConfig socketConfig;

	@Autowired
	private ActivityService activityService;

    @Override
    public void process(String message) {
        for (Map.Entry<String, SocketIOClient> entry : ClientMapService.clientMap.entrySet()) {
            SocketIOClient client = entry.getValue();
            long userId = clientMapService.getUserId(client);
			ImUser user = PGTalkUserCache.getImUser(userId);
			if (!StringUtils.startsWith(user.getMobile(), "+886")) {
				continue;
			}
			ImMessage msg = activityService.activityNotice(userId, message);
			client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
				@Override
				public void onSuccess(String result) {
					log.info("{}接收成功, 抽奖消息推送成功", userId);
				}
				@Override
				public void onTimeout() {
					log.info("{}抽奖消息推送超時", userId);
				}
			}, encryptUtil.encrypt(JSONObject.toJSONString(msg), socketConfig.getChatSecretKey()));
        }
    }
}
