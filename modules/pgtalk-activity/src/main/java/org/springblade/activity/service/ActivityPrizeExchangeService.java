package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.ActivityPrizeExchange;
import org.springblade.im.activity.vo.ActivityPrizeExchangeVO;

/**
 * <p>
 * 奖品管理 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
public interface ActivityPrizeExchangeService extends IService<ActivityPrizeExchange> {

    Result<PgPage<ActivityPrizeExchangeVO>> prizeList(Integer pageNo);
}
