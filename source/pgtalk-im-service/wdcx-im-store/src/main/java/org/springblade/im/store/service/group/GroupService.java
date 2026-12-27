package org.springblade.im.store.service.group;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.store.mapper.ImUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author azx
 */
@SuppressWarnings({"rawtypes", "unchecked"})
@Service
@Slf4j
public class GroupService {

	@Autowired
	private ImUserMapper imUserMapper;

	@Autowired
	private BladeStringRedis bladeRedis;

	public List<Map<String, Object>> getAllMemberFromCache(long groupId) {
		String cacheKey = "GroupMemberCache:" + groupId;
		List<Map<String, Object>> list = new ArrayList<>();
		Map<String, String>  memberCache = bladeRedis.hGetAll(cacheKey);
		if (bladeRedis.exists(cacheKey) && memberCache != null && memberCache.size() > 0) {
			//遍历map中的值
			for (String value : memberCache.values()) {
				Map<String, Object> memberInfo = JSONObject.parseObject(value, Map.class);
				list.add(memberInfo);
			}
			return list;
		} else {
			list = imUserMapper.selectFriendList(groupId);
			// 添加缓存数据
			if (list != null) {
				Map<String, String> data = new HashMap<>();
				for (Map<String, Object> map : list) {
					if (map.get("userId") != null) {
						data.put(map.get("userId").toString(), JSONObject.toJSONString(map));
					}
				}
				bladeRedis.getHashOps().putAll(cacheKey, data);
				bladeRedis.expire(cacheKey, 86400L);
			}
		}
		return list;
	}
}
