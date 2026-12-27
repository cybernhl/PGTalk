package org.springblade.im.dispatcher.service;

import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.push.service.PushTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author Tyd
 * @date 2021/07/09 9:52
 */
@Service
public class PushService extends PushTemplate {

    @Autowired
    private GroupService groupService;

    @Override
    public Map<String, String> getPushCustom(ImMessage message) {
        Map<String, String> custom = super.getPushCustom(message);
        Map<String, Object> groupInfo = groupService.getGroupInfo(message.getFromId(), message.getDestId());
        custom.put("imageIconUrl", groupInfo.getOrDefault("groupHead", "").toString());
        custom.put("groupName", groupInfo.getOrDefault("groupName", "").toString());
        custom.put("fromName", groupInfo.getOrDefault("name", "").toString());
        return custom;
    }
}
