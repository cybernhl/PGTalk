package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Result;
import org.springblade.im.live.entity.LiveClassify;
import org.springblade.im.mapper.LiveClassifyMapper;
import org.springblade.live.service.LiveClassifyService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 直播分类 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
@Service
public class LiveClassifyServiceImpl extends ServiceImpl<LiveClassifyMapper, LiveClassify> implements LiveClassifyService {


    @Override
    public Result<List<Map<String,Object>>> liveClassify() {
        return Result.createSuccessData(this.listMaps(Wrappers.<LiveClassify>lambdaQuery().select(LiveClassify::getId, LiveClassify::getName, LiveClassify::getIcon)
                .eq(LiveClassify::getStatus, IsEnable.enabled.getCode())
                .orderByAsc(LiveClassify::getSort)));
    }


}
