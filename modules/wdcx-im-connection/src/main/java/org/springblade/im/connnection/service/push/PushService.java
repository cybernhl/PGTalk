package org.springblade.im.connnection.service.push;

import org.apache.commons.lang3.StringUtils;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.service.group.GroupService;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 推送服务类
 *
 * @author Tyd
 * @date 2020/07/13 19:31
 */
@Service
public class PushService {

    @Autowired
    private GroupService groupService;

    public Map<String, String> getPushCustom(ImMessage message) {
        Map<String, String> custom = new HashMap<>();
        custom.put("fromType", String.valueOf(message.getFromType()));
        custom.put("fromName", message.getFromName());
        custom.put("imageIconUrl", message.getImageIconUrl());
        custom.put("content", message.getContent());
        custom.put("groupName", "");
        if (message.getFromType() == IMConstants.MSG_FROM_GROUP) {
            Map<String, Object> groupInfo = groupService.getGroupInfo(message.getDestId());
            custom.put("imageIconUrl", groupInfo.getOrDefault("groupHead", "").toString());
            custom.put("groupName", groupInfo.getOrDefault("groupName", "").toString());
            custom.put("fromName", groupService.getGroupMemberInfo(message.getFromId(), message.getDestId()).getOrDefault("name", "").toString());
        }
        if (IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST == message.getMessageType()
                || IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST == message.getMessageType()) {
            custom.put("isChina", isChina(message.getDestId()) + "");
        }
        return custom;
    }

    /**
     * 是否中国区
     *
     * @param userId
     * @return
     */
	public boolean isChina(long userId) {
        ImUser user = PGTalkUserCache.getImUser(userId);
		if (Objects.isNull(user)) {
			return false;
		}
		if (!StringUtils.contains(user.getMobile(), "+86")) {
			return false;
		}
		return true;
	}
}
