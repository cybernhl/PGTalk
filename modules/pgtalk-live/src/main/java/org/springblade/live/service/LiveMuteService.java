package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.live.entity.LiveMute;
import org.springblade.live.model.dto.OperatorDTO;

import java.util.List;

/**
 * <p>
 * 直播禁言 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-19
 */
public interface LiveMuteService extends IService<LiveMute> {

    /**
     * 是否被禁言
     * @param userId 用户id
     * @param anchorId 主播id
     * @return true 是 false 否
     */
    boolean isMute(Long userId, Long anchorId);

    Result mute(Long userId, OperatorDTO dto);

    Result cancelMute(Long userId, OperatorDTO dto);

    List<Long> batchGetLiveMute(List<String> userIdList, Long anchorId);

	List<Long> getLiveRoomMuteList(Long anchorId);
}
