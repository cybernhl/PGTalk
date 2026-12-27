package org.springblade.im.dispatcher.service;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@SuppressWarnings({"unchecked"})
@Service
@Slf4j
public class GroupService {

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private BladeStringRedis bladeStringRedis;

    public List<Map<String, Object>> getAllMemberFromCache(long groupId) {
        String cacheKey = "GroupMemberCache:" + groupId;
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, String> memberCache = bladeStringRedis.hGetAll(cacheKey);
        if (bladeStringRedis.exists(cacheKey) && memberCache != null && memberCache.size() > 0) {
            //遍历map中的值
            for (String value : memberCache.values()) {
                Map<String, Object> memberInfo = JSONObject.parseObject(value, Map.class);
                list.add(memberInfo);
            }
            return list;
        } else {
            list = jdbc.queryForList(
                    "select a.userId, a.receiveTip,a.role,a.silence, ext,joinType,IFNULL(a.markName,b.name) name,b.id,b.headUrl,b.province,b.city,b.district,b.sign from im_group_member a INNER JOIN im_group g on g.id = a.groupId INNER JOIN im_user b on a.userId=b.id where groupId=? and isAccept=1 group by userId", groupId);
            // 添加缓存数据
            Map<String, String> data = new HashMap<>();
            for (Map<String, Object> map : list) {
                if (map.get("userId") != null) {
                    data.put(map.get("userId").toString(), JSONObject.toJSONString(map));
                }
            }
            stringRedisTemplate.opsForHash().putAll(cacheKey, data);
        }
        return list;
    }
}
