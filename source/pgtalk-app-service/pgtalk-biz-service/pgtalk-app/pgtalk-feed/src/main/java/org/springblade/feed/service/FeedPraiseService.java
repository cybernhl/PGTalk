package org.springblade.feed.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.feed.entity.FeedPraise;
import org.springblade.im.feed.vo.FeedPraiseVO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
public interface FeedPraiseService extends IService<FeedPraise> {
	//朋友圈點贊
	FeedPraise getFeedPraise(long feedId,Long userId);
	//朋友圈點贊
    Result addFeedPraise(long feedId, Long loginUserId);
	//清除點贊
    Result cancelPraise(long feedId, long userId);
	//刪除朋友圈
    boolean removeFeedPraise(Long feedId);
	//獲取點贊詳情
    List<FeedPraiseVO> getFeedPraiseList(Set<String> ids, Long feedId, boolean isPublic);
	//統計點贊人數
    Integer statisticsPraiseNum(Long userId);
	//獲取朋友圈點贊用戶
	PgPage<FeedPraiseVO> getPraisePersonList(long feedId, PageDTO pageDTO);

	Integer countPraise(Long feedId);
}
