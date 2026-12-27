package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.enums.Language;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.live.entity.LiveCaveat;
import org.springblade.im.mapper.LiveCaveatMapper;
import org.springblade.live.service.LiveCaveatContentService;
import org.springblade.live.service.LiveCaveatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * <p>
 * 直播警告 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-30
 */
@Service
public class LiveCaveatServiceImpl extends ServiceImpl<LiveCaveatMapper, LiveCaveat> implements LiveCaveatService {

    @Autowired
    private LiveCaveatContentService liveCaveatContentService;

	@Autowired
	private BladeStringRedis bladeStringRedis;

    private List<String> getDefaultCaveat() {
        return baseMapper.getDefaultCaveat();
    }

    @Override
    public List<String> getLiveCaveat(String language) {
        String key = RedisConstant.LIVE_CAVEAT + language;
        String result = bladeStringRedis.get(key);
        if (StringUtils.isNotBlank(result)) {
            return Arrays.asList(StringUtils.split(result, ","));
        }
        List<String> caveat = Lists.newArrayList();
        if (Language.繁体.getLang().equalsIgnoreCase(language)) {
            caveat = getDefaultCaveat();
        } else {
            caveat = liveCaveatContentService.getLiveCaveat(language);
        }
        if (caveat.size() > 0) {
			bladeStringRedis.set(key, StringUtils.join(caveat, ","));
        }
        return caveat;
    }

}
