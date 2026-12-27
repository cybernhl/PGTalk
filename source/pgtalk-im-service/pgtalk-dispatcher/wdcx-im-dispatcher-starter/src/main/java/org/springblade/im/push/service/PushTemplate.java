package org.springblade.im.push.service;

import org.apache.commons.lang3.StringUtils;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 推送服务类
 *
 * @author Tyd
 * @date 2020/07/13 19:31
 */
@Service
public class PushTemplate {

    @Autowired
    private BladeRedis bladeRedis;

    public Map<String, String> getPushCustom(ImMessage message) {
        Map<String, String> custom = new HashMap<>();
        custom.put("fromType", String.valueOf(message.getFromType()));
        custom.put("fromName", message.getFromName());
        custom.put("imageIconUrl", message.getImageIconUrl());
        custom.put("content", message.getContent());
        custom.put("groupName", "");
        return custom;
    }

    /**
     * 是否中国区
     *
     * @param userId 用户
     * @return 是否中国区
     */
    public boolean isChina(long userId) {
        String key = PGTalkUserCache.PGTALK_USER_CACHE + "::" + PGTalkUserCache.USER_CACHE_ID + userId;
        ImUser user = bladeRedis.get(key);
        if (Func.isNull(user)) {
            return false;
        }
        if (!StringUtils.contains(user.getMobile(), "+86")) {
            return false;
        }
        return true;
    }
}
