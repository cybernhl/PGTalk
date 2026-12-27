package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.user.entity.UserSetting;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
public interface UserSettingService extends IService<UserSetting> {

    UserSetting saveUserSetting(Long userId);

    UserSetting initUserSetting(long userId);

	List<UserSetting> getSettingList(Integer isVip);

    int updateSearchQrcode(long userId, int searchQrcode);

    int updateUserNearbyShow(long userId);

    UserSetting getUserSetting(long userId);

    int updateUserRock(long userId) throws IOException;

    UserSetting getSetting(long userId);

    /**
     * 设置皮肤
     * @param userId
     * @param msgSkin
     * @param skin
     * @return
     */
    int updateUserSeting(long userId, String msgSkin, String skin);

    boolean updateAgreeJoinGroup(long userId, int agreeJoinGroup);
}
