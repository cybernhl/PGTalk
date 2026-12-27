package org.springblade.common.cache.user;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class UserRedisMap {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final DeviceType[] DEVICE_TYPE_LIST = {DeviceType.MOBILE,DeviceType.WEB};

	public void addUserIpToRedis(long userId, DeviceType deviceType, String value) {
        log.info("{}設備：{}, 建立連接：{}", userId, deviceType.getDesc(), value);
        bladeStringRedis.set(RedisConstant.getUserIpStringKey(userId, deviceType.getValue()), value);
    }

    public void removeUserIpFromRedis(long userId, int deviceType) {
        log.info("{}設備：{}, 斷開連接", userId, deviceType);
		bladeStringRedis.del(RedisConstant.getUserIpStringKey(userId, deviceType));
    }

	public Map<DeviceType,String> getUserServerIp(long userId) {
		Map<DeviceType,String> deviceTypeMap = new EnumMap<>(DeviceType.class);
		try {
			DeviceType[] deviceTypes = DEVICE_TYPE_LIST;
			List<String> userIpKey = getUserIpKey(userId, deviceTypes);
			List<String> list = bladeStringRedis.mGet(userIpKey);
			for (int i = 0 ; i < deviceTypes.length; i++) {
				String serverIp = list.get(i);
				if (StringUtil.isNotBlank(serverIp)) {
					deviceTypeMap.put(deviceTypes[i],serverIp);
				}
			}
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		return deviceTypeMap;
	}

    public String getUserIp(long userId, DeviceType deviceType) {
        try {
            String mobile = bladeStringRedis.get(RedisConstant.getUserIpStringKey(userId, deviceType.getValue()));
            if (Func.isNotBlank(mobile)) {
                return mobile;
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }

    public List<String> getUserIpKey(long userId) {
        try {
        	return getUserIpKey(userId,DEVICE_TYPE_LIST);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return new ArrayList<>();
    }

	public List<String> getUserIpKey(long userId,DeviceType... deviceTypes) {
		List<String> list = new ArrayList<>();
		try {
			for (DeviceType deviceType: deviceTypes) {
				list.add(RedisConstant.getUserIpStringKey(userId,deviceType.getValue()));
			}
			return list;
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		return list;
	}

    public String getUserIp(long userId, int deviceType) {
        try {
            String ipAddress = bladeStringRedis.get(RedisConstant.getUserIpStringKey(userId, deviceType));
            if (Func.isNotBlank(ipAddress)) {
				return ipAddress;
            }
            return "";
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return "";
        }
    }
}
