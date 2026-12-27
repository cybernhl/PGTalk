package org.springblade.im.connnection.notice;

import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.service.chat.ClientConnectService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springblade.common.mq.entity.ImMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Tyd
 * @date 2020/07/28 20:27
 */
@Component
@Slf4j
public class ActivityNotice {

    @Autowired
    private ClientConnectService connectService;

	@Autowired
	private MsgManager msgManager;

	@Autowired
	private BladeStringRedis bladeRedis;

	@Autowired
	private ImSocketConfig imSocketConfig;

	@Autowired
	private EncryptUtil encryptUtil;

    /**
     * 推送活动公告消息
     *
     * @author Tyd
     * @date 2020/4/11 15:28
     */
    public void sendActivityNotice(long userId, SocketIOClient client) {
        List<String> list = msgManager.getActivity(userId);
        if (list != null) {
            for (int i = list.size() - 1; i >= 0; i--) {
                ImMessage msg = JSONObject.parseObject(list.get(i), ImMessage.class);
                if (connectService.isOffline(userId)) {
                    log.info("用户离线不推送抽奖公告,{}", msg.getMessageType());
                    continue;
                }
                log.info("{}取抽奖公告出队列，开始推送抽奖公告，需要消息确认{}", userId, JSONObject.toJSONString(msg));
				bladeRedis.rPop(RedisConstant.ACTIVITY + userId);
                client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
                    @Override
                    public void onSuccess(String result) {
                        log.info("{}收到抽奖公告消息", userId);
                    }

                    @Override
                    public void onTimeout() {
                        log.info("{}抽奖公告推送超时了", userId);
                    }
                }, encryptUtil.encrypt(JSONObject.toJSONString(msg), imSocketConfig.getChatSecretKey()));
            }

        }
    }
}
