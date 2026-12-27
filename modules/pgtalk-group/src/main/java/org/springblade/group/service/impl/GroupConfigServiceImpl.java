package org.springblade.group.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.group.entity.GroupConfig;
import org.springblade.im.mapper.GroupConfigMapper;
import org.springblade.group.service.GroupConfigService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 群组级别设置 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Service
public class GroupConfigServiceImpl extends ServiceImpl<GroupConfigMapper, GroupConfig> implements GroupConfigService {

    @Override
    public GroupConfig getConfigByLevel(Integer level) {
        return baseMapper.selectOne(new QueryWrapper<>(new GroupConfig().setLevel(level)));
    }

    @Override
    public List<GroupConfig> getGroupConfig() {
        return baseMapper.selectGroupConfigList();
    }
}
