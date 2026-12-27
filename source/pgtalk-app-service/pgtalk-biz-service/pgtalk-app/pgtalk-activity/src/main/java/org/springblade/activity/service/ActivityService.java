package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.activity.model.dto.BuyLotteryCountDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.Activity;
import org.springblade.im.activity.entity.ActivityPrize;

/**
 * <p>
 * 活动 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface ActivityService extends IService<Activity> {

    Result startActivity(Long userId);

    Result getMain(Long userId);

    Result lottery(Long userId);

	@GlobalTransactional
	Double handlingRedEnvelopes(Long userId, ActivityPrize prize);

	Result activityPage(Long userId);

    Result buyLotteryCount(BuyLotteryCountDTO dto);

	Result handlingPTRedEnvelopeActivity(Long userId, Activity activity);
}
