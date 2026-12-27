package org.springblade.im.connnection.listener.handle;

import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;

import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.listener.SubscribeMessageService;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springblade.common.mq.entity.ImMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 主播开播通知
 *
 * @author Tyd
 * @date 2021/02/03 9:37
 */
@Slf4j
@Service("anchorOpenNotice")
public class AnchorOpenNoticeServiceImpl implements SubscribeMessageService {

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
        JSONObject jsonObject = JSONObject.parseObject(message);
        Long anchorId = jsonObject.getLong("anchorId");
        for (Map.Entry<String, SocketIOClient> entry : ClientMapService.clientMap.entrySet()) {
            SocketIOClient client = entry.getValue();
            long userId = clientMapService.getUserId(client);
            if (userId != anchorId) {
                ImMessage msg = anchorOpenNotice(userId, message);
                client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
                    @Override
                    public void onSuccess(String result) {
                        log.info("{}收到主播开播消息", userId);
                    }

                    @Override
                    public void onTimeout() {
                        log.info("{}主播开播推送超时了", userId);
                    }
                }, encryptUtil.encrypt(JSONObject.toJSONString(msg), socketConfig.getChatSecretKey()));
            }
        }
    }

    /**
     * 主播开播
     * @param userId
     * @return
     */
    public ImMessage anchorOpenNotice(long userId, String message) {
        ImMessage msg = new ImMessage();
        msg.setDestId(userId);
        msg.setFromId(IMConstants.ROBOT_ID);
        msg.setFromName(IMConstants.ROBOT_NAME);
        msg.setContent(StringUtils.defaultString(bladeStringRedis.get("AnchorOpenNoticeContent"), "Hello~目前直播區有新頻道開播唷！、快來去看看是不是你喜歡的話題吧～"));
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_LIVE_ANCHOR_OPEN);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

}
