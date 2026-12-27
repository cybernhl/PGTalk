package org.springblade.common.cache.user;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class UserDoNotDisturbManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;


	public static final String User_Turn_On_Do_Not_Disturb = "UserTurnOnDoNotDisturb:";


	public void addUserTurnOnDoNotDisturb(long userId, String turnOnDoNotDisturbRule) {
		bladeStringRedis.set(User_Turn_On_Do_Not_Disturb + userId, turnOnDoNotDisturbRule);
	}

	public String getUserTurnOnDoNotDisturb(long userId) {
		return bladeStringRedis.get(User_Turn_On_Do_Not_Disturb + userId);
	}

	public void delUserTurnOnDoNotDisturb(long userId) {
		bladeStringRedis.del(User_Turn_On_Do_Not_Disturb + userId);
	}

	public boolean exiUserKey(long userId) {
		return bladeStringRedis.exists(User_Turn_On_Do_Not_Disturb + userId);
	}


	public List<Long>  getAllUserTime(List<Long> userIdList) {

		Map<Long, String> map = new HashMap<>();
		List<String> ids = new ArrayList<>();
		for (Long userId : userIdList) {
			ids.add(User_Turn_On_Do_Not_Disturb + userId);
		}
		List<String> result = bladeStringRedis.getRedisTemplate().opsForValue().multiGet(ids);
		if (result == null) {
			return null;
		}
		for (int i = 0; i < userIdList.size(); i++) {
			String s = ids.get(i);
			String[] split = s.split(":");
			String s1 = result.get(i);
			if (s1 !=null){
				map.put(Long.valueOf(split[1]),s1);
			}
		}

		Date now = DateUtils.now();
		List<Long> list = new ArrayList<>();
		for (Map.Entry<Long, String> entry : map.entrySet()) {
			boolean inTime = DateUtils.isInTime(entry.getValue(), now);
			if (inTime) {
				list.add(entry.getKey());
			}
		}

		return list;
	}


}

