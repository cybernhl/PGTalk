package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.friend.entity.FriendMark;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
public interface FriendMarkMapper extends BaseMapper<FriendMark> {

    List<Map<String, Object>> selectUserFriendMark(@Param("userId") long userId, @Param("friendId") long friendId);

    List<HashMap<String, Object>> selectUserMarkFriend(@Param("userId") long userId, @Param("markId") long markId);

    Map<String, Object> selectMarks(@Param("userId") long userId,@Param("friendId") long friendId);
}
