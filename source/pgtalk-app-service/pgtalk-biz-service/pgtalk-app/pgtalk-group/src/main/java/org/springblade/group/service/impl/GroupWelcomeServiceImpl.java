package org.springblade.group.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.im.group.entity.GroupWelcome;
import org.springblade.im.mapper.GroupWelcomeMapper;
import org.springblade.group.service.GroupWelcomeService;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
@Service
public class GroupWelcomeServiceImpl extends ServiceImpl<GroupWelcomeMapper, GroupWelcome> implements GroupWelcomeService {


    /***
     *
     * @Title: getWelcomeList
     * @Description: 查询欢迎语列表
     * @param @param pageNo
     * @param @return    参数
     * @return Page    返回类型
     * @throws
     */
    @Override
    public PgPage<GroupWelcome> getWelcomeList(Integer pageNo) {
        IPage<GroupWelcome> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNo, 10);
        return PgPage.of(this.page(page, Wrappers.<GroupWelcome>lambdaQuery().eq(GroupWelcome::getIsused, 1).orderByAsc(GroupWelcome::getSort)));
    }
}
