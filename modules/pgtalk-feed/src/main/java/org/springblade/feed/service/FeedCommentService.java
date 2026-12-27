package org.springblade.feed.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.feed.entity.FeedComment;
import org.springblade.im.feed.vo.FeedCommentVO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
public interface FeedCommentService extends IService<FeedComment> {
	//添加朋友圈評論
    Result addFeedComment(long feedId, String text,  Long loginUserId, long replyId);
	//刪除評論
	Result delFeedComment(long userId, long commentId);
	//通過内容id刪除評論
    boolean removeFeedComment(Long feedId);
	//獲取評論列表
    List<FeedCommentVO> getFeedCommentList(Set<String> ids, Long feedId, boolean isPublic);
	//統計評論數量
    Integer statisticsCommentNum(Long userId);
	//獲取朋友圈評論用戶
	PgPage<FeedCommentVO> getFeedCommentList(long feedId, PageDTO pageDTO);
}
