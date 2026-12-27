package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.live.entity.LiveFans;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.FansDetailDTO;
import org.springblade.live.model.dto.FansListDTO;
import org.springblade.live.model.dto.SubscribeDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-20
 */
public interface LiveFansService extends IService<LiveFans> {

	/**
	 * 取消關注
	 * @param userId
	 * @param subscribeDTO
	 * @return
	 */
    Result subscribe(Long userId, SubscribeDTO subscribeDTO);

    List<Map<String,Object>> getFansList(Long loginUserId, PageDTO pageDTO);

    int getFansCount(FansDetailDTO fansDetailDTO);

    int getFansCount(Long userId, LocalDateTime begTime, LocalDateTime endTime);

    List<LiveFans> getSubscribeList(List<Long> liveUserIdList, Long fansUserId);

    int getSubscribe(Long liveUserId, Long fansUserId);

    /**
     * 获取粉丝用户列表
     * @param liveUserId 主播id
     * @return id列表
     */
    List<Long> getFansUserIdList(long liveUserId);
}
