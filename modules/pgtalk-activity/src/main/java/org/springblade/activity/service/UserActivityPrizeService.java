package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.UserActivityPrize;

import java.util.List;

/**
 * <p>
 * 用户奖品记录 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface UserActivityPrizeService extends IService<UserActivityPrize> {

    void saveUserActivityPrize(Long userId, Integer prize, Integer amount);

    List<UserActivityPrize> getUserPrizeByUserId(Long userId);
}
