package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.live.entity.LiveGift;

/**
 * <p>
 * 直播礼物 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
public interface LiveGiftService extends IService<LiveGift> {

    Result giftList(Integer currencyType);

    LiveGift getGiftInfo(Long giftId);
}
