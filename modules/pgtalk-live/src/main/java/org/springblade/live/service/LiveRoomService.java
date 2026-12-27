package org.springblade.live.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.live.dto.LiveUserInfo;
import org.springblade.im.live.dto.LivingRoomDTO;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.agora.enums.AgoraRealTimeMessageEventType;
import org.springblade.live.model.dto.*;
import org.springblade.live.model.vo.EnterLiveRoomVo;
import org.springblade.live.model.vo.LiveRoomInfo;
import org.springblade.live.model.vo.LiveViewerVO;
import org.springblade.live.model.vo.StartLiveInfoVO;

import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
public interface LiveRoomService extends IService<LiveRoom> {

    /**
     * 直播列表
     */
    List<Map<String, Object>> getLiveRoomList(Long userId, LivingRoomDTO livingRoomDTO);

	List<Map<String, Object>> getOpenLiveRoomList(Long userId, LivingRoomDTO livingRoomDTO);

	/**
     * 正在开播数量
     * @return
     */
    Integer getInProgressNum(Long userId);

    /**
     * 关注主播列表
     */
    List<Map<String, Object>> getSubscribeRoomList(SubscribeLiveDTO subscribeLiveDTO, Long userId);

    /**
     * 进入房间
     */
    Result enterLiveRoom(Long userId, EnterRoomDTO enterRoomDTO);

    /**
     * 离开房间
     */
    Result quickLiveRoom(Long userId, LiveRoomDTO liveRoomDTO);

    /**
     * 主播开播
     */
	Result<StartLiveInfoVO> startLiveRoom(ImUser user, StartLiveRoomDTO startLiveRoomDTO);

    /**
     * 停止直播
     */
    Result stopLiveRoom(Long userId);

    /**
     * 获取观众数量
     */
    Result<Long> getOnlineViewerCount(LiveRoomDTO liveRoomDTO, Long userId) throws URISyntaxException;

    /**
     * 获取观众列表
     */
    List<LiveUserInfo> getOnlineViewer(ViewerDTO viewerDTO) throws URISyntaxException, ExecutionException, InterruptedException;

    /**
     * 获取推荐主播
     * @param userId
     */
    List<Map<String, Object>> getRecommendRoomList(Long userId);


    /**
     * 获取直播房间信息
     * @param liveId
     * @param userId
     * @return
     */
    EnterLiveRoomVo getRoomInfo(Long liveId, Long userId);

    LiveRoom findByAnchorId(long anchorId);

    LiveRoomInfo getOneLiveRoom(Long recordId, Long userId);

	LiveRoomInfo getLiveRoomStatus(Long userId, Long anchorId);

	boolean updateLiveUserStatus(Long userId, String operator, Integer status);

	void updateAchievementValue (long liveId, long userId, int type, int userRole);

	void updateAchievementValue(long liveId, long userId, int type);

	void updateRestStatus(Long userId, AgoraRealTimeMessageEventType type);

	void handlingLive(Long userId);

	IPage<Map<String,Object>> getLiveRoomOpenApi(LivingRoomDTO livingRoomDTO);

	List<LiveRoom> getOpenLiveAnchorIds(List<Long> anchorIds);

	List<Long> getOpenLiveAnchorIds();

	LiveViewerVO getOnlineViewerList(ViewerDTO viewerDTO) throws ExecutionException, InterruptedException;

	LiveViewerVO getAllOnlineViewerList(ViewerDTO viewerDTO) throws ExecutionException, InterruptedException;

	Result<Boolean> updateRoomInfo(Long userId, StartLiveRoomDTO startLiveRoomDTO);

	List<LiveUserInfo> liveTopThreeLeaderboard(Long liveId);
}
