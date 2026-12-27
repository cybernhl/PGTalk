package org.springblade.im.connnection.service.group;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class GroupService {

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private BladeStringRedis bladeRedis;

	public boolean isGroupMember(long userId, long groupId) {
		String cacheKey = "GroupMemberCache:" + groupId;
		String cacheMember = bladeRedis.hGet(cacheKey, userId + "");
		if (Func.isNotBlank(cacheMember)) {
			return true;
		} else {
			String sql = "select a.userId,a.receiveTip,IFNULL(a.markName,b.name) name,b.id,b.headUrl,b.province,b.city,b.district,b.sign from im_group_member a LEFT JOIN im_user b on(a.userId=b.id) where groupId=? and userId=? and isAccept=1 group by userId";
			List<Map<String, Object>> list = jdbc.queryForList(sql, groupId, userId);
			return list.size() > 0;
		}
	}

	public Map<String, Object> getGroupMemberInfo(long userId, long groupId) {
		String cacheKey = "GroupMemberCache:" + groupId;
		String cacheMember = bladeRedis.hGet(cacheKey, userId + "");
		Map<String, Object> groupInfo = new HashMap<>();
		if (Func.isNotBlank(cacheMember)) {
			groupInfo = JSONObject.parseObject(cacheMember);
		} else {
			String sql = "select a.userId,a.receiveTip,IFNULL(a.markName,b.name) name,b.id,b.headUrl,b.province,b.city,b.district,b.sign from im_group_member a LEFT JOIN im_user b on(a.userId=b.id) where groupId=? and userId=? and isAccept=1 group by userId";
			List<Map<String, Object>> list = jdbc.queryForList(sql, groupId, userId);
			if (list.size() > 0) {
				groupInfo = list.get(0);
			}
		}
		return groupInfo;
	}

	public Map<String, Object> getGroupInfo(long groupId) {
		String groupSql = "select * from im_group where id=?";
		List<Map<String, Object>> grouplist = jdbc.queryForList(groupSql, groupId);
		Map<String, Object> groupInfo = new HashMap<>();
		if (grouplist.size() > 0 && grouplist.get(0) != null) {
			Map<String, Object> group = grouplist.get(0);
			groupInfo.put("groupName", group.getOrDefault("name", ""));
			groupInfo.put("groupHead", group.getOrDefault("headUrl", ""));
		}
		return groupInfo;
	}

	public boolean isReceiveTip(long userId, long groupId) {
		Map<String, Object> groupInfo = getGroupMemberInfo(userId, groupId);
		String receiveTip = groupInfo.containsKey("receiveTip") ? groupInfo.get("receiveTip").toString() : "1";
		if (StringUtils.equals(receiveTip, "1")) {
			return true;
		}
		return false;
	}

}
