package org.springblade.im.dispatcher.service;

import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.service.PushTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 推送服务类
 *
 * @author Tyd
 * @date 2020/07/13 19:31
 */
@Service
public class PushService extends PushTemplate {

    public Map<String, String> getPushCustom(ImMessage message) {
        Map<String, String> custom = super.getPushCustom(message);
        if (IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST == message.getMessageType()
                || IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST == message.getMessageType()) {
            custom.put("isChina", isChina(message.getDestId()) + "");
        }
        return custom;
    }
}
