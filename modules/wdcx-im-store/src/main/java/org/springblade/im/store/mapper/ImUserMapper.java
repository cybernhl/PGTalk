package org.springblade.im.store.mapper;

import org.apache.ibatis.annotations.Param;
import org.springblade.im.store.entity.VoiceChatRoom;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 基础用户 Mapper 接口
 * </p>
 *
 * @author azx
 * @since 2020-07-01
 */
public interface ImUserMapper {

    List<Map<String, Object>> selectFriendList(@Param("groupId") Long groupId);

    Map<String, Object> selectFriendListByUserId(@Param("groupId") Long groupId, @Param("userId") Long userId);
}
