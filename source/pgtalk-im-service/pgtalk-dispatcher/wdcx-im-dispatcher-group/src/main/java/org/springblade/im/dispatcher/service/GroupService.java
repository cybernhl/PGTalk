package org.springblade.im.dispatcher.service;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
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
                    "select a.userId, a.receiveTip,a.role,a.silence, ext,joinType,IFNULL(a.markName,b.name) name,b.id,b.headUrl,b.province,b.city,b.district,b.sign from im_group_member a INNER JOIN im_group g on g.id=a.groupId INNER JOIN im_user b on(a.userId=b.id) where groupId=? and isAccept=1 group by userId ORDER BY rand()", groupId);
            // 添加缓存数据
            Map<String, String> data = new HashMap<>();
            for (Map<String, Object> map : list) {
                if (map.get("userId") != null) {
                    data.put(map.get("userId").toString(), JSONObject.toJSONString(map));
                }
            }
            bladeStringRedis.getHashOps().putAll(cacheKey, data);
        }
        return list;
    }

    public Map<String, Object> getGroupInfo(long userId, long groupId) {
        String cacheKey = "GroupMemberCache:" + groupId;
        String cacheMember = bladeStringRedis.hGet(cacheKey, userId + "");
        Map<String, Object> groupInfo = new HashMap<>();
        if (cacheMember != null) {
            groupInfo = JSONObject.parseObject(cacheMember, Map.class);
        } else {
            String sql = "select a.userId,a.receiveTip,IFNULL(a.markName,b.name) name,b.id,b.headUrl,b.province,b.city,b.district,b.sign from im_group_member a LEFT JOIN im_user b on(a.userId=b.id) where groupId=? and userId=? and isAccept=1 group by userId";
            List<Map<String, Object>> list = jdbc.queryForList(sql, groupId, userId);
            if (list.size() > 0) {
                groupInfo = list.get(0);
            }
        }
        String groupSql = "select * from im_group where id = ?";
        List<Map<String, Object>> grouplist = jdbc.queryForList(groupSql, groupId);
        if (grouplist.size() > 0 && grouplist.get(0) != null) {
            groupInfo.put("groupName", grouplist.get(0).get("name") != null ? grouplist.get(0).getOrDefault("name", "").toString() : "");
            groupInfo.put("groupHead", grouplist.get(0).get("headUrl") != null ? grouplist.get(0).getOrDefault("headUrl", "").toString() : "");
        }
        return groupInfo;
    }
}
