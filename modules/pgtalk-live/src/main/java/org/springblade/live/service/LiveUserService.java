package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.live.dto.LiveUserDTO;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.user.entity.ImUser;

/**
 * <p>
 * 主播 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
public interface LiveUserService extends IService<LiveUser> {

    /**
     * 用户申请直播
     *
     * @param userId   用户ID
     * @param liveUser 用户信息
     */
    boolean saveLiveUser(Long userId, LiveUserDTO liveUser);

    Result getAuditStatus(Long userId);

    LiveUser getAnchorUser(Long userId);

    int getLiveUserStatus(Long userId);
}
