package org.springblade.friend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.Result;
import org.springblade.friend.service.FriendGroupService;
import org.springblade.friend.service.FriendService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.friend.entity.FriendGroup;
import org.springblade.im.mapper.FriendGroupMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
@Slf4j
public class FriendGroupServiceImpl extends ServiceImpl<FriendGroupMapper, FriendGroup> implements FriendGroupService {

    @Autowired
    private FriendService friendService;

	// 分组设置
	public static final int MAX_FRIEND_GROUP = 20;

    /**
     * 创建好友分组
     *
     * @param userId
     * @param name
     * @return
     */
    @Override
    public Result createFriendGroup(Long userId, String name) {
        List<FriendGroup> list = this.lambdaQuery().eq(FriendGroup::getUserId, userId).list();
        if (list != null && list.size() >= MAX_FRIEND_GROUP) {
            return Result.createFail(TipConstant.MAX_GROUP);
        }
        FriendGroup friendGroup = new FriendGroup();
        friendGroup.setUserId(userId);
        friendGroup.setCreateTime(System.currentTimeMillis());
        friendGroup.setName(name);
        friendGroup.setSort(list.size() + 1);
        friendGroup.setIsdefault(0);
        save(friendGroup);
        return Result.createSuccessData(friendGroup);
    }

    /**
     * 设置默认分组
     *
     * @param userId
     */
    @Override
    public void setDefaultFriendGroup(Long userId) {
		List<FriendGroup> list = this.lambdaQuery().eq(FriendGroup::getUserId, userId).eq(FriendGroup::getIsdefault, 1).list();
        if (list != null && list.size() == 0) {
            // 没有默认分组创建默认分组
            FriendGroup friendGroup = new FriendGroup();
            friendGroup.setUserId(userId);
            friendGroup.setCreateTime(System.currentTimeMillis());
            friendGroup.setName("我的好友");
            friendGroup.setSort(0);
            friendGroup.setIsdefault(1);
            save(friendGroup);
            friendService.updateFriendGroup(friendGroup.getId(), userId);
        } else {
            FriendGroup defaultGroup = getDefaultGroup(userId);
            friendService.updateFrindGroupByGroupId(defaultGroup.getId(), userId, 0L);
        }
    }

    /**
     * 获取我的分许列表
     *
     * @param userId
     * @return
     */
    @Override
    public Map<String, Object> getUserFriends(Long userId) {
        Map<String, Object> mygroup = new HashMap<>();
		List<FriendGroup> groups = this.lambdaQuery().eq(FriendGroup::getUserId, userId).orderByAsc(FriendGroup::getSort).list();
		if (groups != null) {
            for (FriendGroup friendGroup : groups) {
                mygroup.put("gid", friendGroup.getId());
                mygroup.put("gname", friendGroup.getName());
                // TODO In 查詢
                List<Map<String, Object>> friendsInfo = friendService.getFriendInfo(userId, friendGroup.getId());
                mygroup.put("friends", friendsInfo);
            }
        }  else {
			setDefaultFriendGroup(userId);
		}
        return mygroup;
    }

    /**
     * 更新分组名称
     *
     * @param userId
     * @param gid
     * @param name
     * @return
     */
    @Override
    public Result updateFriendGroupInfo(Long userId, Long gid, String name) {
        FriendGroup friendGroup = getFriendGroup(gid);
        if (friendGroup == null || friendGroup.getUserId().longValue() != userId) {
            return Result.createFail(TipConstant.UPDATE_ERROR);
        }
        friendGroup.setName(name);
        this.updateById(friendGroup);
        return Result.createSuccessData(friendGroup);
    }

    /**
     * 删除分组
     *
     * @param userId
     * @param gid
     * @return
     * @throws IOException
     */
    @Override
    public Result removeFriendGroup(Long userId, Long gid) throws IOException {
        FriendGroup friendGroup = getFriendGroup(gid);
        if (friendGroup == null || friendGroup.getUserId().longValue() != userId) {
            // 未查到分组信息
            return Result.createFail(TipConstant.DEL_SUCCESS);
        }
        if (friendGroup.getIsdefault() == 1) {
            return Result.createFail(TipConstant.DEFAULT_GROUP_NOT_DEL);
        }
        FriendGroup defaultGroup = getDefaultGroup(userId);
        //  删除当前分组
        removeById(friendGroup);
        //  更新当前分组好友到默认群组
        friendService.updateFrindGroupByGroupId(defaultGroup.getId(), userId, gid);
        return Result.createSuccessData(this.getUserFriends(userId));
    }

    /**
     * 将好友移动到分组
     *
     * @param userId
     * @param destId
     * @param gid
     * @return
     * @throws IOException
     */
    @Override
    public Result updateFriendGroup(Long userId, Long destId, Long gid) throws IOException {
        int row = friendService.updateFrindGroupByGroupId(gid, userId, destId);
        if (row > 0) {
            return Result.createSuccessData(this.getUserFriends(userId));
        }
        return Result.createFail(TipConstant.UPDATE_ERROR);
    }

    /**
     * 更新分组排序
     *
     * @param userId
     * @param gid
     * @param sort   新的位置
     * @return
     * @throws IOException
     */
    @Override
    public Result updateFriendGroupSort(Long userId, Long gid, int sort) throws IOException {
        FriendGroup friendGroup = getFriendGroup(gid);
        if (friendGroup == null || friendGroup.getUserId().longValue() != userId) {
            return Result.createFail(TipConstant.UPDATE_ERROR);
        }
        int oldsort = friendGroup.getSort();
        friendGroup.setSort(sort);
        if (oldsort > sort) {
            baseMapper.increaseFriendGroupSort(oldsort, userId, sort);
            save(friendGroup);
        } else {
            baseMapper.decreaseFriendGroupSort(sort, userId, oldsort);
            save(friendGroup);
        }
        return Result.createSuccessData(this.getUserFriends(userId));
    }

    public FriendGroup getFriendGroup(long gid) {
        return baseMapper.selectById(gid);
    }

    public FriendGroup getDefaultGroup(long userId) {
		return this.lambdaQuery().eq(FriendGroup::getUserId, userId).eq(FriendGroup::getIsdefault, 1).one();
    }
}
