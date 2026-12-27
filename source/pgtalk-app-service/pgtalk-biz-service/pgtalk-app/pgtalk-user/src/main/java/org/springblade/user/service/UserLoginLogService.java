package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.user.entity.UserLoginLog;

/**
 * <p>
 * 用户登录日志表 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
public interface UserLoginLogService extends IService<UserLoginLog> {

    /**
     * 记录登录日志
     *
     * @param userId
     * @param ip
     * @param device
     */
    void saveLoginLog(Long userId, String ip, int device);

    UserLoginLog lastLoginRecord(Long userId);

	Result getLastLoginInfo(Long userId);
}
