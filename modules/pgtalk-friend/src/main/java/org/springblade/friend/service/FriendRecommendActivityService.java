package org.springblade.friend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.friend.entity.FriendRecommendActivity;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 推荐好友活动 服务类
 * </p>
 *
 * @author azxF=
 * @since 2020-12-29
 */
public interface FriendRecommendActivityService extends IService<FriendRecommendActivity> {

    FriendRecommendActivity getRecommendActivityList();

    boolean checkRecommendActivity(Long userId, Long createTime);

    List<Map<String, Object>> getFriendRecommendList(Long userId, Integer sex);

    List<Map<String, Object>> asyncAddFriendList(Long userId, List<Long> userIdList);
}
