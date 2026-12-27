package org.springblade.im.dispatcher.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.dispatcher.handler.base.SysMsgHandler;
import org.springblade.im.dispatcher.service.MsgCounterService;
import org.springblade.im.dispatcher.service.PushService;
import org.springblade.im.push.service.UserIsTurnOnDoNotDisturbService;
import org.springblade.im.push.producer.ProducerManger;
import org.springblade.im.push.service.ChatHandlerManager;
import org.springblade.im.push.service.SyncChatHandlerManager;
import org.springblade.im.push.service.UserCacheManger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 叫車服務系統消息處理
 *
 * @author Tyd
 * @date 2021/12/14 16:47
 */
@Slf4j
@Service("callTaxiMsgHandler")
public class CallTaxiMsgHandler implements SysMsgHandler {

    @Autowired
    private PushService pushService;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private SyncChatHandlerManager syncChatHandlerManager;

    @Autowired
    private UserCacheManger userCacheManger;

    @Autowired
    private MsgCounterService msgCounterService;

    @Autowired
    private ChatHandlerManager chatHandlerManager;

    @Autowired
    private UserIsTurnOnDoNotDisturbService turnOnDoNotDisturbService;

    @Override
    public void messageProcessing(long toId, ImMessage data) {
        // 同步到移动端
        syncChatHandlerManager.doSendOtherDeviceMsg(data);

        //判断用户在哪台服务器上
        Map<DeviceType, String> serverIp = userCacheManger.getOnlineServerIp(toId);
        boolean isOnline = !serverIp.isEmpty();
        // 好友离线直接推送信息，在线转发消息
        if (isOnline) {
            //判断用户在哪台服务器上
            chatHandlerManager.sendForwardMsgAndGetOnline(toId, data, serverIp);
        } else {
            JSONObject jsonObject = JSON.parseObject(data.getContent());
            int traState = jsonObject.getIntValue("traState");
            //判斷用戶是否開啓免打擾
            boolean doNotDisturb = turnOnDoNotDisturbService.isTurnOnDoNotDisturb(toId);
            if (!doNotDisturb){
                if (traState == 2 || traState == 3 || traState == 4 || traState == 5) {
                    log.info("用户：{}不在线,转离线推送", toId);
                    producerManger.sendNotice(toId, data, pushService.getPushCustom(data));
                }
            }
        }
        msgCounterService.saveMsgCounter(data, toId, isOnline);
    }

    @Override
    public boolean isMessageStrategy(Integer messageType) {
        return messageType.equals(IMConstants.MSG_TYPE_CALL_TAXI_STATUS);
    }
}
