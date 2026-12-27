package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.mapper.ApplicationManagerMapper;
import org.springblade.im.third.entity.ApplicationManager;
import org.springblade.third.service.ApplicationManagerService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 应用管理 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-15
 */
@Service
public class ApplicationManagerServiceImpl extends ServiceImpl<ApplicationManagerMapper, ApplicationManager> implements ApplicationManagerService {
    @Override
    public ApplicationManager getApplicationByAppId(String appId) {
        return baseMapper.selectOne(new QueryWrapper<ApplicationManager>().lambda().eq(ApplicationManager::getAppId, appId));
    }
}
