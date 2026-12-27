package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.mapper.UserSettingMapper;
import org.springblade.im.user.entity.UserSetting;
import org.springblade.user.cache.UserSettingCacheManager;
import org.springblade.user.service.UserSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
@Service
public class UserSettingServiceImpl extends ServiceImpl<UserSettingMapper, UserSetting> implements UserSettingService {

    @Autowired
    private UserSettingCacheManager userSettingCacheManager;

    @Override
	@RedisLock(value = "getUserSetting:", param = "#userId")
    public UserSetting getUserSetting(long userId) {
        UserSetting userSetting = userSettingCacheManager.getUserSetting(userId);
        if (userSetting != null) {
            return userSetting;
        }
        UserSetting check = this.lambdaQuery().eq(UserSetting::getUserId, userId).one();
        if (check == null) {
            UserSetting setting = saveUserSetting(userId);
            userSettingCacheManager.cacheUserSetting(userId, setting);
            return setting;
        } else {
            userSettingCacheManager.cacheUserSetting(userId, check);
            return check;
        }
    }

    @Override
    public UserSetting saveUserSetting(Long userId) {
        UserSetting setting = initUserSetting(userId);
        this.save(setting);
        return setting;
    }

    @Override
    public UserSetting initUserSetting(long userId) {
		UserSetting userSetting = new UserSetting();
		userSetting.setUserId(userId);
		userSetting.setMsgSkin("");
		userSetting.setSkin("");
		userSetting.setLevel(1);
		userSetting.setIncome(new BigDecimal(0));
		userSetting.setGoldCount((long) 0);
		userSetting.setGiftGoldCount((long) 0);
		userSetting.setVip(0);
		userSetting.setIsvip(0);
		userSetting.setVipType(0);
		userSetting.setVipExpire(0L);
		userSetting.setVipExp(0L);
		userSetting.setSearchQrcode(1);
		userSetting.setIsRock(1);
		userSetting.setNearbyShow(0);
		userSetting.setIsFansShow(1);
		userSetting.setIsTurnOnDoNotDisturb(0);
		userSetting.setTurnOnDoNotDisturbRule("");
		userSetting.setAutoUseDiscount(1);
		userSetting.setAutoLogoutTime(60);
		return userSetting;
    }

    @Override
    public List<UserSetting> getSettingList(Integer isVip) {
        return baseMapper.selectList(new QueryWrapper<>(new UserSetting().setIsvip(isVip)));
    }

    @Override
    public int updateSearchQrcode(long userId, int searchQrcode) {
        UserSetting setting = getUserSetting(userId);
        if (Func.isEmpty(setting) || Func.isEmpty(setting.getId())) {
            setting = initUserSetting(userId);
        }
        setting.setSearchQrcode(searchQrcode);
        boolean update = this.saveOrUpdate(setting);
        userSettingCacheManager.cacheUserSetting(userId, setting);
        return update ? 1 : 0;
    }

    /**
     * 更新用户是否显示在附近的人
     *
     * @author Tyd
     * @date 2020/4/15 15:13
     */
    @Override
    public int updateUserNearbyShow(long userId) {
        UserSetting setting = getUserSetting(userId);
        if (Func.isEmpty(setting) || Func.isEmpty(setting.getId())) {
            setting = initUserSetting(userId);
        }
        int modifyStatus = setting.getNearbyShow() == 0 ? 1 : 0;
        setting.setNearbyShow(modifyStatus);
        boolean update = this.saveOrUpdate(setting);
        userSettingCacheManager.cacheUserSetting(userId, setting);
        return update ? 1 : 0;
    }

    @Override
    public int updateUserRock(long userId) {
        int row = 0;
        UserSetting setting = getUserSetting(userId);
        if (Func.isEmpty(setting) || Func.isEmpty(setting.getId())) {
            setting = initUserSetting(userId);
        }
        int modifyStatus = setting.getIsRock() == 0 ? 1 : 0;
        setting.setIsRock(modifyStatus);
        this.saveOrUpdate(setting);
        userSettingCacheManager.cacheUserSetting(userId, setting);
        row = 1;
        return row;
    }

    @Override
    public UserSetting getSetting(long userId) {
        return this.lambdaQuery().eq(UserSetting::getUserId, userId).one();
    }


    @Override
    public int updateUserSeting(long userId, String msgSkin, String skin) {
        int row = 0;
        UserSetting setting = getSetting(userId);
        if (setting != null) {
            setting.setMsgSkin(msgSkin);
            updateById(setting);
            userSettingCacheManager.cacheUserSetting(userId, setting);
            row = 1;
        } else {
            UserSetting userSetting = new UserSetting();
            userSetting.setUserId(userId);
            userSetting.setMsgSkin(msgSkin);
            userSetting.setSkin(skin);
            userSetting.setLevel(1);
            userSetting.setIncome(new BigDecimal(0));
            userSetting.setGoldCount((long) 0);
            userSetting.setGiftGoldCount((long) 0);
            userSetting.setVip(0);
            userSetting.setIsvip(0);
            userSetting.setVipType(0);
            userSetting.setVipExpire(0L);
            userSetting.setVipExp(0L);
            userSetting.setSearchQrcode(1);
            userSetting.setIsRock(1);
			userSetting.setNearbyShow(0);
			userSetting.setIsFansShow(1);
			userSetting.setIsTurnOnDoNotDisturb(0);
			userSetting.setTurnOnDoNotDisturbRule("");
			userSetting.setAutoUseDiscount(1);
			userSetting.setAutoLogoutTime(60);
            save(userSetting);
            userSettingCacheManager.cacheUserSetting(userId, userSetting);
            row = 1;
        }
        return row;
    }

    @Override
    @Transactional
    public boolean updateAgreeJoinGroup (long userId,int agreeJoinGroup) {
        UserSetting setting = getUserSetting(userId);
        if (setting == null || setting.getSearchQrcode() == null) {
            userSettingCacheManager.clearCacheUserSetting(userId);
            setting = getUserSetting(userId);
        }
        boolean success = updateById(setting);
        userSettingCacheManager.cacheUserSetting(userId, setting);
        return success;
    }
}
