package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.mp.support.BladePage;
import org.springblade.im.live.dto.LiveMessageSearchDTO;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.vo.LiveCustomizeContentVO;
import org.springblade.im.live.vo.LiveMessageInfoVO;
import org.springblade.im.live.vo.LivePlaybackRecordVO;
import org.springblade.im.live.vo.LiveRoomRecordVO;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 直播记录 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-20
 */
public interface LiveRoomRecordService extends IService<LiveRoomRecord> {

    long saveRecord(LiveRoom liveRoom);

    LiveRoomRecord updateRecord(LiveRoom liveRoom, Long achievementValue, int audienceCount);

    List<LiveRoomRecordVO> getLiveRoomRecordList(Long userId, Integer type, LocalDateTime begDateTime, LocalDateTime endDataTime);

    List<Map<String,Object>> getLiveRoomRecordGroup(Long userId, Integer type, PageDTO pageDTO);

    LiveRoomRecord getLastLiveRoomRecord(LiveRoom liveRoom,Boolean isFinish);

	Long getLastFinishLiveRoomRecord(Long anchorId);

	LiveRoomRecord getLastLiveRoomRecord(Long anchorId);

    Long getLastLiveRoomRecordId(Long anchorId);

    List<Long> selectLiveRoomRecord (List<Long> userIdList);

	Result generateLiveShareAddress(@RequestBody Map<String, String> params);

    List<LiveCustomizeContentVO> getAnchorAchievementValueList(Long userId, Integer searchType, boolean isOpenLivePriority, Integer pageSize, Long liveClassifyId);

	BladePage<LiveMessageInfoVO> getLiveMessage(LiveMessageSearchDTO dto);

    PgPage<LivePlaybackRecordVO> getLivePlaybackRecord(Long userId, PageDTO pageDTO);
}
