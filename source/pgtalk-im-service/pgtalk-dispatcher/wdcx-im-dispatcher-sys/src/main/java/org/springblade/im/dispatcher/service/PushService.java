package org.springblade.im.dispatcher.service;

import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.im.push.service.PushTemplate;
import org.springframework.beans.factory.annotation.Autowired;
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
        return super.getPushCustom(message);
    }
}
