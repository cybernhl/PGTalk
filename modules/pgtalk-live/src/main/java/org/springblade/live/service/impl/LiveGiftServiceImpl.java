package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Result;
import org.springblade.im.live.entity.LiveGift;
import org.springblade.im.mapper.LiveGiftMapper;
import org.springblade.live.service.LiveGiftService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 直播礼物 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
@Service
public class LiveGiftServiceImpl extends ServiceImpl<LiveGiftMapper, LiveGift> implements LiveGiftService {

    @Override
	@Cacheable(cacheNames = "LiveGiftListCache", key = "#currencyType")
	public Result giftList(Integer currencyType) {
        return Result.createSuccessData(this.listMaps(Wrappers.<LiveGift>lambdaQuery()
                .select(LiveGift::getId, LiveGift::getIcon, LiveGift::getName, LiveGift::getPrice, LiveGift::getGiftType, LiveGift::getAnimation, LiveGift::getAnimationType)
                .eq(LiveGift::getStatus, IsEnable.enabled.getCode())
				.eq(LiveGift::getCurrencyType, currencyType)
                .orderByAsc(LiveGift::getSort)));
    }

	@Override
	@Cacheable(cacheNames = "LiveGiftCache#86400", key = "#giftId")
	public LiveGift getGiftInfo(Long giftId) {
		return this.lambdaQuery().eq(LiveGift::getId, giftId).one();
	}
}
