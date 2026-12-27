package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import org.springblade.common.constant.ParamConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.common.utils.Result;
import org.springblade.im.operation.entity.Version;
import org.springblade.im.mapper.VersionMapper;
import org.springblade.operation.service.VersionService;
import org.springblade.system.cache.ParamCache;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.regex.Pattern;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
@Service
public class VersionServiceImpl extends ServiceImpl<VersionMapper, Version> implements VersionService {

    @Override
    public Result getUpdateVersion(String curVersion, int device) {
        Version version = getVersion(device);
        HashMap<String, Object> map = Maps.newHashMap();
        if (version!=null&&versionCompare(curVersion, version.getVersions()!=null?version.getVersions():"")) {
            map.put("key", true);
            map.put("value", version.getUrl());
            return Result.createSuccessData(map);
        } else {
            map.put("key", false);
            map.put("value", "");
            return Result.createSuccessData(map);
        }
    }

    /**
     * 版本比较
     *
     * @param currentVersion
     *            当前版本号
     * @param newVersion
     *            新版本号
     * @return
     */
    private static boolean versionCompare(String currentVersion, String newVersion) {
        String regx = "^\\d+((\\.\\d+)?)+";
        boolean flag = false;
        if (!Pattern.matches(regx, currentVersion) || !Pattern.matches(regx, newVersion)) {
            flag = false;
        } else {
            String[] current = currentVersion.split("\\.");
            String[] newv = newVersion.split("\\.");
            for (int i = 0; i < newv.length; i++) {
                if (i > (current.length - 1)) {
                    flag = false;
                    break;
                }
                if (Integer.parseInt(current[i]) == Integer.parseInt(newv[i])) {
                    continue;
                } else if (Integer.parseInt(current[i]) > Integer.parseInt(newv[i])) {
                    flag = false;
                    break;
                } else {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    @Override
	public Version getVersion(Integer device) {
		return this.lambdaQuery().eq(Version::getPlatform, 0).eq(Version::getIsUpdate, 1).eq(Version::getDevice, device).orderByDesc(Version::getId).last("LIMIT 1").one();
	}

	@Override
	public Result hide(String curVersion, Integer device) {
		Version version = getVersion(device);
		if (Func.isNotEmpty(version)) {
			if (curVersion.equals(version.getVersions())) {
				return Result.createSuccessData("false");
			}
			boolean versionCompare = org.springblade.core.tool.utils.Version.of(curVersion).gt(version.getVersions());
			if (versionCompare) {
				String isEnable = ParamCache.getValue(ParamConstant.IS_ENABLE_HIDE_FUNCTION);
				return Result.createSuccessData(isEnable);
			} else {
				return Result.createSuccessData("false");
			}
		}
		return Result.createSuccessData("true");
	}
}
