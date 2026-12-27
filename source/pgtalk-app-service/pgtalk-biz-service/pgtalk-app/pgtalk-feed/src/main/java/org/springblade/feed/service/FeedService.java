package org.springblade.feed.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.MongoPage;
import org.springblade.common.model.PgPage;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.feed.model.dto.LifeSearchDTO;
import org.springblade.im.feed.dto.FeedAddDTO;
import org.springblade.im.feed.dto.FeedUpdateDTO;
import org.springblade.im.feed.entity.Feed;
import org.springblade.im.feed.vo.FeedDetailVO;
import org.springblade.im.feed.vo.FeedVO;
import org.springblade.mongo.model.document.FeedDoc;
import org.springblade.mongo.model.document.FeedDocVo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
public interface FeedService extends IService<Feed> {
	//獲取朋友圈
	MongoPage<FeedDocVo> getFeed(long userId, int pageNo);
	//獲取life貼文
	FeedDoc getFeedByExt(String ext);
	//刪除朋友圈
	void deleteFeed(long feedId, long userId);
	//新增朋友圈
	Feed addFeed(FeedAddDTO feedAddDTO);
	//獲取一條朋友圈
	FeedDocVo getOneFeed(long feedId, long userId);
	//獲取朋友圈詳情
    FeedDetailVO getFeedDetail(long feedId, long userId, long friendId);
	//獲取mongodb一條朋友圈是否追蹤
    FeedDocVo getOneFeedVo(long feedId, long userId);
	//修改朋友圈
    void updateFeed(long userId, String userName, String headUrl);
	//刪除朋友圈
    void deleteFriendFeed(long userId, long destId);
	//獲取我的朋友圈
    MongoPage getMyFeed(long userId, MongoPage page);
	//獲取用戶朋友圈
    MongoPage getUserFeed(long userId, long destId, MongoPage page);
	//獲取朋友的朋友圈
    PgPage<FeedDetailVO> getFriendFeed(long userId, long friendId, int pageNo);
	//搜索朋友圈
    MongoPage searchFeed(long userId, long year, int month, int pageNo);
	//用户设置朋友圈权限
    boolean setFeedAuth(long userId, long friendId, int priv, int direct);
	//獲取前三張圖片
    Map<String,Object> getFeedAlbum(long userId);
	//获取好友关键信息
    Map<String, Object> getFeedAuth(long userId, long friendId);
	//照片墻
	MongoPage<FeedDocVo> photoWall(int pageNo, Long userId, Long feedId, String version,Integer lifeSort);
    //隨機展示life
	MongoPage<FeedDocVo> lifeFeedRandom(Long userId, Integer pageNo,Integer lifeSort);
	//朋友全搜索
	MongoPage<FeedDocVo> lifeFeedSearch(Long userId, LifeSearchDTO dto);
	//朋友圈匯總數據
	Map<String,Object> getFeedCollect(long feedUserId, long fansUserId);
	//刪除朋友圈
	@Transactional(rollbackFor = Exception.class)
	void deleteUserFeed(Long userId);

	Feed getDbFeed(Long userId, Long feeId);

	/**
	 * 修改life發文
	 * @param userId
	 * @return
	 */
	Feed updateFeed(Long userId,FeedUpdateDTO feedUpdateDTO);

	//展示熱門的6條數據
	List<FeedVO> getNewSixHotLifeList(long userId);

	/**
	 * 更新分享數量
	 * @param userId
	 * @param feedId
	 * @return
	 */
	boolean updateShareNumber(Long userId, Long feedId, Integer count);
}
