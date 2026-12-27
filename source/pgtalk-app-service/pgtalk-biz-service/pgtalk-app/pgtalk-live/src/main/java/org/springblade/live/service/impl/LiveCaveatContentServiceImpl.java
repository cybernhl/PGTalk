package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.live.entity.LiveCaveatContent;
import org.springblade.im.mapper.LiveCaveatContentMapper;
import org.springblade.live.service.LiveCaveatContentService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 直播警告内容 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-30
 */
@Service
public class LiveCaveatContentServiceImpl extends ServiceImpl<LiveCaveatContentMapper, LiveCaveatContent> implements LiveCaveatContentService {

    @Override
    public List<String> getLiveCaveat(String language) {
        return baseMapper.getLiveCaveat(language);
    }

}
