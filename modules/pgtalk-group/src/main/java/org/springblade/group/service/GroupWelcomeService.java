package org.springblade.group.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.im.group.entity.GroupWelcome;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
public interface GroupWelcomeService extends IService<GroupWelcome> {

    /**
     * 欢迎列表
     * @param pageNo
     * @return
     */
    PgPage<GroupWelcome> getWelcomeList(Integer pageNo);
}
