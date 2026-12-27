package org.springblade.friend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.friend.entity.FriendGroup;

import java.io.IOException;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface FriendGroupService extends IService<FriendGroup> {

    Result createFriendGroup(Long userId, String name);

    void setDefaultFriendGroup(Long userId);

    Result updateFriendGroupInfo(Long userId, Long gid, String name);

    Result removeFriendGroup(Long userId, Long gid) throws IOException;

    Result updateFriendGroup(Long userId, Long destId, Long gid) throws IOException;

    Result updateFriendGroupSort(Long userId, Long gid, int sort) throws IOException;

    Map<String, Object> getUserFriends(Long userId);

}
