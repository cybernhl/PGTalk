package org.springblade.friend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.friend.service.FriendMarkService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.friend.entity.FriendMark;
import org.springblade.im.mapper.FriendMarkMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
@Service
public class FriendMarkServiceImpl extends ServiceImpl<FriendMarkMapper, FriendMark> implements FriendMarkService {

    /**
     * 移除标签好友
     *
     * @param userId
     * @param friendId
     * @return
     */
    @Override
    public int removeMarkFriend(Long userId, Long markId, Long friendId) {
        return baseMapper.delete(new QueryWrapper<>(new FriendMark().setFriendId(friendId).setUserId(userId).setMarkId(markId)));
    }

    /**
     * 移除标签好友
     *
     * @param userId
     * @param friendId
	 */
    @Override
	public void removeMarkFriend(Long userId, Long friendId) {
		this.remove(Wrappers.lambdaQuery(FriendMark.class)
			.or(item -> item.eq(FriendMark::getFriendId, friendId)
				.eq(FriendMark::getUserId, userId))
			.or(item -> item.eq(FriendMark::getFriendId, userId)
				.eq(FriendMark::getUserId, friendId)))
		;
	}

    /**
     * 获取好友标签列表
     *
     * @param userId
     * @param friendId
     * @return
     */
    @Override
    public List<Map<String, Object>> getUserFriendMark(long userId, long friendId) {
        return baseMapper.selectUserFriendMark(userId, friendId);
    }


    /**
     * 获取标签好友列表
     *
     * @param userId
     * @param markId
     * @return
     */
    @Override
    public List<HashMap<String, Object>> getUserMarkFriend(long userId, long markId) {
        return baseMapper.selectUserMarkFriend(userId, markId);
    }

    @Override
    public int deleteFriendMarkByMarkId(long userId, long markId) {
        return baseMapper.delete(new QueryWrapper<>(new FriendMark().setUserId(userId).setMarkId(markId)));
    }

    public FriendMark getFriendMark (Long userId, Long markId, Long friendId) {
        return baseMapper.selectOne(new QueryWrapper<>(new FriendMark().setUserId(userId).setMarkId(markId).setFriendId(friendId)));
    }

    /**
     * 把好友添加到标签
     *
     * @param userId
     * @param markId
     * @param friendId
     * @return
     */
    @Override
    public boolean addFriendToMark(Long userId, Long markId, String friendId) {
        FriendMark friendMark = getFriendMark(userId,markId, Long.parseLong(friendId));
        if(friendMark == null) {
            friendMark = new FriendMark();
        }
        friendMark.setCreateTime(System.currentTimeMillis());
        friendMark.setFriendId(new Long(friendId));
        friendMark.setMarkId(markId);
        friendMark.setUserId(userId);
        return saveOrUpdate(friendMark);
    }

    /**
     * 添加好友标签
     *
     * @param userId
     * @param friendId
     * @return
     */
    @Override
    public Result addFriendMark(Long userId, Long friendId, String markIds) {
		// 先移除用户好友标签
		this.deleteFriendMarkByFriendId(userId, friendId);
		if (Func.isNotBlank(markIds)) {
			String[] ids = markIds.split(",");
			FriendMark friendMark = null;
			List<FriendMark> list = Lists.newLinkedList();
			for (String markId : ids) {
				friendMark = new FriendMark();
				friendMark.setCreateTime(System.currentTimeMillis());
				friendMark.setFriendId(friendId);
				friendMark.setMarkId(new Long(markId));
				friendMark.setUserId(userId);
				list.add(friendMark);
			}
			if (list.size() > 0) {
				boolean saveBatch = this.saveBatch(list);
				if (!saveBatch) {
					return Result.createFail(TipConstant.ERROR);
				}
			}
		}
		return Result.createSimpleSuccess(TipConstant.ADD_SUCCESS);
    }

    @Override
    public int deleteFriendMarkByFriendId(long userId, long friendId) {
        return baseMapper.delete(new QueryWrapper<>(new FriendMark().setUserId(userId).setFriendId(friendId)));
    }

    @Override
    public Map<String,Object> getUserMark (long userId,long friendId) {
        return baseMapper.selectMarks(userId,friendId);
    }

    @Override
	public String getUserMarkString(long userId,long friendId) {
		return Func.toStr(getUserMark(userId, friendId).getOrDefault("marks", StringPool.EMPTY));
	}

	@Override
	public boolean deleteFriendMarkByUserId(long userId) {
		return this.remove(Wrappers.<FriendMark>lambdaQuery().eq(FriendMark::getUserId, userId).or().eq(FriendMark::getFriendId, userId));
	}

}
