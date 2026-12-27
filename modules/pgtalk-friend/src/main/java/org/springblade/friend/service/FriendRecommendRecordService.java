package org.springblade.friend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.friend.entity.FriendRecommendRecord;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-29
 */
public interface FriendRecommendRecordService extends IService<FriendRecommendRecord> {

    List<FriendRecommendRecord> getRecommendFriend(Long userId);

    void saveRecommendFriendRecord(long userId, long friendId);
}
