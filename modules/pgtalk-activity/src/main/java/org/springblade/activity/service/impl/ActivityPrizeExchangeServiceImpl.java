package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.ActivityPrizeExchange;
import org.springblade.im.activity.vo.ActivityPrizeExchangeVO;
import org.springblade.im.mapper.ActivityPrizeExchangeMapper;
import org.springblade.activity.service.ActivityPrizeExchangeService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 奖品管理 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
@Service
public class ActivityPrizeExchangeServiceImpl extends ServiceImpl<ActivityPrizeExchangeMapper, ActivityPrizeExchange> implements ActivityPrizeExchangeService {

    @Override
    public Result<PgPage<ActivityPrizeExchangeVO>> prizeList(Integer pageNo) {
        Page<ActivityPrizeExchangeVO> exchangePage = new Page<>();
        exchangePage.setCurrent(pageNo);
        exchangePage.setSize(10);
        List<ActivityPrizeExchangeVO> list = baseMapper.prizeList(exchangePage);
        exchangePage.setRecords(list);
        return Result.createSuccessData(PgPage.of(exchangePage));
    }
}
