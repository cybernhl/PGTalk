package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.feed.entity.FeedFans;
import org.springblade.im.feed.vo.FeedSubscribe;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author azx
 * @since 2021-03-09
 */
public interface FeedFansMapper extends BaseMapper<FeedFans> {

    List<FeedFans> selectFeedFansList(@Param("feedUserId") Long feedUserId);

    List<FeedSubscribe> getFeedSubscribeList(IPage<?> page, @Param("fansUserId") Long fansUserId);

	List<FeedSubscribe> getFeedSubscribeUserList(IPage<?> page, @Param("userId") Long userId);

	List<FeedFans> selectSubscribeUserIdList(@Param("fansUserId") Long fansUserId);
}
