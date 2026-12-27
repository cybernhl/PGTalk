package org.springblade.group.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.group.entity.GroupTransLog;
import org.springblade.im.mapper.GroupTransLogMapper;
import org.springblade.group.service.GroupTransLogService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Service
public class GroupTransLogServiceImpl extends ServiceImpl<GroupTransLogMapper, GroupTransLog> implements GroupTransLogService {

    @Override
    public List<GroupTransLog> getGroupTransLog(Long groupId, Long userId, Long destId) {
        return baseMapper.selectList(new QueryWrapper<>(new GroupTransLog().setStatus(0).setUserId(userId).setGroupId(groupId).setDestId(destId)));
    }

    @Override
    public int updateGroupTransLog(int status, long userId, long destId, long groupId) {
        return baseMapper.update(new GroupTransLog().setStatus(status),new QueryWrapper<>(new GroupTransLog().setUserId(userId).setDestId(destId).setGroupId(groupId)));
    }
}
