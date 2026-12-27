package org.springblade.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.user.entity.UserLocationLog;
import org.springblade.im.user.dto.NearbyBusinessSearchDTO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
public interface UserLocationLogService extends IService<UserLocationLog> {

    /**
     * 附近的人
     * @param userId
     * @param longitude
     * @param latitude
     * @param sex
     * @param pageNo
     * @return
     */
    Result peopleNearby(Long userId, Double longitude, Double latitude, String sex, Integer pageNo);

    /**
     * 清除定位
     * @param userId
     */
    void clearLocation(Long userId);

    IPage findPeopleNearby(Integer pageNo, String sex, List<Long> memberIds, Long userId);

    /**
     * 刷新定位
     * @param userId
     * @param longitude
     * @param latitude
     */
    void refreshPositioning(Long userId, Double longitude, Double latitude);

	/**
	 * 获取用户定位信息，獲取附近商家
	 * @param nearbyBusinessSearchDTO
	 * @return
	 */
    Result nearbyBusinesses(NearbyBusinessSearchDTO nearbyBusinessSearchDTO);
}
