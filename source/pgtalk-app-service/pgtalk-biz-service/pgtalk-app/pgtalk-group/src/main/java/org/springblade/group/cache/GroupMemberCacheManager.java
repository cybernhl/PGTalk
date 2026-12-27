package org.springblade.group.cache;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Tyd
 * @date 2020/12/07 17:43
 */
@Component
public class GroupMemberCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String USER_GROUP_JOIN_KEY="groupJoin_";

    public Map<String, Object> getGroupMember(Long groupId, Long userId) {
        String cacheKey = "GroupMemberCache:" + groupId;
        String cacheString = bladeStringRedis.hGet(cacheKey, userId + "");
        Map<String, Object> res = null;
        if (StringUtils.isNotBlank(cacheString)) {
            res = JSONObject.parseObject(cacheString, HashMap.class);
        }
        return res;
    }

    public Map<String, String> getAllGroupMember(Long groupId) {
        String cacheKey = "GroupMemberCache:" + groupId;
        return bladeStringRedis.hGetAll(cacheKey);
    }

    public int getGroupMemberSize (long groupId) {
		String cacheKey = "GroupMemberCache:" + groupId;
		Long count = bladeStringRedis.hLen(cacheKey);
		return count == null ? 0 : count.intValue();
	}

    public void addGroupMember(long groupId, long userId, Map<String, Object> memCacheObj) {
        String cacheKey = "GroupMemberCache:" + groupId;
        bladeStringRedis.hSet(cacheKey, userId + "", JSON.toJSONString(memCacheObj));
    }

    /**
     * 删除群成员缓存
     *
     * @param groupId 群组Id
     * @param userId 成员Id
     */
    public void removeGroupMemberCache(long groupId, long userId) {
        String cacheKey = "GroupMemberCache:" + groupId;
        bladeStringRedis.hDel(cacheKey, userId + "");
    }

    public void expireGroupMemberCache(long groupId,int second) {
        String cacheKey = "GroupMemberCache:" + groupId;
        bladeStringRedis.expire(cacheKey, second);
    }

    public Integer getGroupJoinType(long userId, long groupId) {
        String joinType = bladeStringRedis.get(USER_GROUP_JOIN_KEY + userId + "|" + groupId);
        if (Func.isNotBlank(joinType)) {
            return Integer.parseInt(joinType);
        }
        return null;
    }

    public void deleteGroupJoinType(long userId, long groupId) {
        bladeStringRedis.del((USER_GROUP_JOIN_KEY + userId + "|" + groupId));
    }

    public void setGroupJoinType(long userId, long groupId, String ext) {
        if (!bladeStringRedis.exists((USER_GROUP_JOIN_KEY + userId + "|" + groupId))) {
            Object jsonType = JSON.parse(ext);
            bladeStringRedis.set((USER_GROUP_JOIN_KEY + userId + "|" + groupId), jsonType.toString());
        }
    }
}
