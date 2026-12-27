package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.mapper.AdvertMapper;
import org.springblade.im.operation.entity.Advert;
import org.springblade.operation.service.AdvertService;
import org.springblade.system.cache.ParamCache;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * 广告管理 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class AdvertServiceImpl extends ServiceImpl<AdvertMapper, Advert> implements AdvertService {


    /**
     * 广告列表
     *
     * @author Tyd
     * @date 2020/4/10 20:11
     */
    @Override
    public Result advertList(Integer advertType, Integer appType) {
        Integer limit = Func.toInt(ParamCache.getValue(SysConfigEnum.首页广告位显示数量.getCode()), 5);
        HashMap<String, Object> map = Maps.newHashMap();
		map.put("advertList", selectAdvertList(advertType, appType, limit));
        return Result.createSuccessData(map);
    }

    public List<Advert> selectAdvertList(Integer advertType, Integer appType, Integer limit) {
		Date nowTime = new Date();
        return this.lambdaQuery()
                .eq(Advert::getAppType, appType)
                .eq(Advert::getAdvertType, advertType)
                .eq(Advert::getPublishFlag, IsEnable.enabled.getCode())
                .and(item -> item.eq(Advert::getIsSetTakeDownTime, 0).or(item1 -> item1.eq(Advert::getIsSetTakeDownTime, 1).le(Advert::getLaunchTime, nowTime).ge(Advert::getTakeDownTime, nowTime)))
                .last("Limit " + limit)
                .orderByAsc(Advert::getSort, Advert::getCreateTime)
                .list();
    }

    /**
     * 广告详情
     *
     * @author Tyd
     * @date 2020/4/10 20:11
     */
    @Override
    public Result<Advert> detail(Long advertId) {
        return Result.createSuccessData(baseMapper.selectById(advertId));
    }
}
