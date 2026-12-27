package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.live.entity.LiveKick;
import org.springblade.live.model.dto.OperatorDTO;

import java.util.Set;

/**
 * <p>
 * 直播踢人 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-19
 */
public interface LiveKickService extends IService<LiveKick> {

    /**
     * 是否被禁止进入直播间
     * @param userId 用户id
     * @param anchorId 主播id
     * @return true 是 false 否
     */
    boolean isKick(Long userId, Long anchorId);

    Result kick(Long userId, OperatorDTO dto);

    Result cancelKicking(Long userId, OperatorDTO dto);

    Result getBlackList(Long userId, OperatorDTO dto);

	Set<Long> getLiveRoomBlackList(Long anchorId);
}
