package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.user.entity.UserAlert;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
public interface UserAlertService extends IService<UserAlert> {

    /**
     * 设置提醒
     * @param userId
     * @param content
     * @param seconds
     * @return
     */
    int addUserAlert(long userId, String content, long seconds);

	List<UserAlert> getUserAlertList(Integer status);

	boolean sendAlert();
}
