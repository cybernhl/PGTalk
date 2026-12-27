package org.springblade.im.connnection.listener.handle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.listener.SubscribeMessageService;
import org.springblade.im.connnection.service.announcement.AnnouncementService;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springblade.common.mq.entity.ImMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 公告通知
 *
 * @author Tyd
 * @date 2021/02/03 9:37
 */
@Slf4j
@Service("announcementMessage")
public class AnnouncementMessageServiceImpl implements SubscribeMessageService {

    @Autowired
    private AnnouncementService announcementService;
    @Autowired
    private ClientMapService clientMapService;

	@Autowired
	private EncryptUtil encryptUtil;

	@Autowired
	private ImSocketConfig socketConfig;

	@Autowired
	private BladeStringRedis bladeStringRedis;

    @Override
    public void process(String message) {
        // TODO 業務修改不做推送
        if (true) {
            return;
        }
        for (Map.Entry<String, SocketIOClient> entry : ClientMapService.clientMap.entrySet()) {
            SocketIOClient client = entry.getValue();
            long userId = clientMapService.getUserId(client);
            ImMessage msg = announcementService.announcementNotice(userId, message);
            client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
                @Override
                public void onSuccess(String result) {
                    log.info("{}收到公告消息", userId);
                    successAckMsg(userId, message);
                }

                @Override
                public void onTimeout() {
                    log.info("{}公告推送超时了", userId);
                }
            }, encryptUtil.encrypt(JSONObject.toJSONString(msg), socketConfig.getChatSecretKey()));
        }
    }

    private void successAckMsg(Long userId, String message) {
        JSONObject announce = JSON.parseObject(message);
        Long announceId = announce.getLong("id");
		bladeStringRedis.set("LastReadAnnounce:" + userId, String.valueOf(announceId));
    }
}
