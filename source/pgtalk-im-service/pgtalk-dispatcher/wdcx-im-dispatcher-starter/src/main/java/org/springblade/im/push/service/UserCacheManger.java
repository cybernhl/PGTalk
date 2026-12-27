package org.springblade.im.push.service;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.user.UserRedisMap;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 用户缓存管理类
 *
 * @author Tyd
 * @date 2020/07/13 19:17
 */
@Slf4j
@Component
public class UserCacheManger {

    @Autowired
    private UserRedisMap userRedisMap;

    public Map<DeviceType, String> getOnlineServerIp(long userId) {
        return userRedisMap.getUserServerIp(userId);
    }
}
