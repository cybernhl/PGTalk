package org.springblade.im.dispatcher.service;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.live.LiveFansCacheManger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 直播
 *
 * @author Tyd
 */
@Service
@Slf4j
public class LiveService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private LiveFansCacheManger liveFansCacheManger;

    public List<Long> getLiveFans(long userId) {
        return jdbcTemplate.queryForList("select fans_user_id from im_live_fans where is_subscribe = 1 and is_receive_msg = 1 and live_user_id = ?", Long.class, userId);
    }

    public Set<String> getLiveFansCache(long userId) {
        boolean cacheExists = liveFansCacheManger.isCacheExists(userId);
        if (cacheExists) {
            return liveFansCacheManger.getLiveFansSet(userId);
        }
        List<Long> liveFans = getLiveFans(userId);
        if (liveFans.size() > 0) {
            Set<String> set = liveFans.stream().map(Object::toString).collect(Collectors.toSet());
            String[] array = set.toArray(new String[]{});
            liveFansCacheManger.addLiveFans(userId, array);
            return set;
        }
        return new HashSet<>();
    }
}
