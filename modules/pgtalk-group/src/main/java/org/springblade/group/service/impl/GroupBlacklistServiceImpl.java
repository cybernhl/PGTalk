package org.springblade.group.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.group.entity.GroupBlacklist;
import org.springblade.im.mapper.GroupBlacklistMapper;
import org.springblade.group.service.GroupBlacklistService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-02-19
 */
@Service
public class GroupBlacklistServiceImpl extends ServiceImpl<GroupBlacklistMapper, GroupBlacklist> implements GroupBlacklistService {

    @Override
    public boolean saveBlacklist(long groupId, long userId) {
        GroupBlacklist blacklist = new GroupBlacklist();
        blacklist.setGroupId(groupId);
        blacklist.setUserId(userId);
        GroupBlacklist temp = baseMapper.selectOne(new QueryWrapper<>(blacklist));
        if (temp != null) {
            return false;
        }
        blacklist.setCreateTime(System.currentTimeMillis());
        return this.save(blacklist);
    }

    @Override
    public boolean removeBlacklist(long groupId, long userId) {
        GroupBlacklist blacklist = new GroupBlacklist();
        blacklist.setGroupId(groupId);
        blacklist.setUserId(userId);
        blacklist = baseMapper.selectOne(new QueryWrapper<>(blacklist));
        if (blacklist == null) {
            return true;
        }
		return this.removeById(blacklist);
    }

    @Override
    public PgPage<Map<String,Object>> getGroupBlacklist(long userId, PageDTO pageDTO) {
        IPage<Map<String,Object>> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
        List<Map<String,Object>> list = baseMapper.selectGroupBlacklist(page, userId);
        page.setRecords(list);
        return PgPage.of(page);
    }

    @Override
    public GroupBlacklist getGroupBlacklist(long groupId, long userId) {
        return baseMapper.selectOne(new QueryWrapper<>(new GroupBlacklist().setGroupId(groupId).setUserId(userId)));
    }

	@Override
	public List<Long> getGroupBlackList(long groupId, List<Long> userIds) {
		return this.lambdaQuery()
			.eq(GroupBlacklist::getGroupId, groupId).in(GroupBlacklist::getUserId, userIds)
			.list().stream().map(GroupBlacklist::getUserId).collect(Collectors.toList());
	}

}
