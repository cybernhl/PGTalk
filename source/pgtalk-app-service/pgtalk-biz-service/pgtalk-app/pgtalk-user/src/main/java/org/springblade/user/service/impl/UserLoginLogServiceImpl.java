package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.UserLoginLogMapper;
import org.springblade.im.user.entity.UserLoginLog;
import org.springblade.user.service.UserLoginLogService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 用户登录日志表 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
@Service
public class UserLoginLogServiceImpl extends ServiceImpl<UserLoginLogMapper, UserLoginLog> implements UserLoginLogService {


    @Override
    public void saveLoginLog(Long userId, String ip, int device) {
        UserLoginLog userLoginLog = new UserLoginLog();
        userLoginLog.setUserId(userId);
        userLoginLog.setDevice(device);
        userLoginLog.setRemoteIp(ip);
		userLoginLog.setCreateTime(DateUtils.now());
        this.save(userLoginLog);
    }

    @Override
    public UserLoginLog lastLoginRecord(Long userId) {
        return this.lambdaQuery().eq(UserLoginLog::getUserId, userId).orderByDesc(UserLoginLog::getCreateTime).last("LIMIT 1").one();
    }

	@Override
	public Result getLastLoginInfo(Long userId) {
		UserLoginLog userLoginLog = this.lastLoginRecord(userId);
		if (Objects.isNull(userLoginLog)) {
			return Result.createSimpleSuccess(601, TipConstant.LOGIN_TOP_NUMBER);
		} else {
			Map<String, Object> result = Maps.newHashMap();
			result.put("device", userLoginLog.getDevice());
			result.put("lastLoginTime", userLoginLog.getCreateTime());
			return Result.getResponse(601, TipConstant.LOGIN_TOP_NUMBER, result);
		}
	}
}
