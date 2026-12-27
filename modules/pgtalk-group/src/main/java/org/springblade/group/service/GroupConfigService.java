package org.springblade.group.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.group.entity.GroupConfig;

import java.util.List;

/**
 * <p>
 * 群组级别设置 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
public interface GroupConfigService extends IService<GroupConfig> {

    GroupConfig getConfigByLevel(Integer level);

    List<GroupConfig> getGroupConfig();
}
