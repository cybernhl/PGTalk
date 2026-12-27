package org.springblade.friend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.friend.entity.FriendMark;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
public interface FriendMarkService extends IService<FriendMark> {

    int removeMarkFriend(Long userId, Long markId, Long friendId);

    void removeMarkFriend(Long userId, Long friendId);

    List<Map<String, Object>> getUserFriendMark(long userId, long friendId);

    List<HashMap<String, Object>> getUserMarkFriend(long userId, long markId);

    int deleteFriendMarkByMarkId(long userId, long markId);

    boolean addFriendToMark(Long userId, Long markId, String friendId);

    Result addFriendMark(Long userId, Long friendId, String markId);

    int deleteFriendMarkByFriendId(long userId, long friendId);

    Map<String,Object> getUserMark(long userId, long friendId);

    String getUserMarkString(long userId, long friendId);

	boolean deleteFriendMarkByUserId(long userId);
}
