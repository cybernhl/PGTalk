package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.live.dto.LeaderboardSearchDTO;
import org.springblade.im.live.entity.LiveConsumptionRecord;
import org.springblade.im.live.entity.LiveGift;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.vo.LeaderboardVO;
import org.springblade.im.live.vo.LiveActivityGiftUserVO;
import org.springblade.im.live.vo.LiveConsumptionRecordVO;
import org.springblade.live.model.dto.GiftRewardDTO;
import org.springblade.live.model.dto.LiveRecordDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 直播消费记录 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
public interface LiveConsumptionRecordService extends IService<LiveConsumptionRecord> {

    Result reward(GiftRewardDTO giftReward);

    Long getGiftAchievementValue(BigDecimal total);

    BigDecimal statisticsTotalIncome(Long anchorId, Long liveId, Integer consumptionType, Integer currencyType);

    Integer statisticsUserCount(Long anchorId,Long liveId);

    Integer statisticsUserCount(Long anchorId,Long liveId,Long userId,Integer consumptionType);

    boolean saveEnterRoomConsumptionRecord(LiveRoomRecord liveRoomRecord, Long userId, BigDecimal payMoney);

    BigDecimal statisticsSumEnterRoomByRecordId(long liveRecordId);

    List<LiveConsumptionRecord> selectByLiveRecordList(Long userId, List<Long> liveRecordList,Integer consumptionType);

    LiveConsumptionRecord selectLiveConsumptionRecord(Long userId,Long recordId,Integer consumptionType);

    List<LiveConsumptionRecordVO> getConsumptionRecord(LiveRecordDTO liveRecordDTO);

	List<LeaderboardVO> liveLeaderboard(LeaderboardSearchDTO dto, boolean isIndex);

	BigDecimal statisticsSumGiftMoneyByRecordId(Long liveRecordId, Integer currencyType);

	LiveConsumptionRecord lastLiveRandomBigPrizeRecord(Long randomGiftId, Long bigPrizeId);

    Long saveRandomGiftConsumptionRecord(Long userId, Long anchorId, Long recordId, Long randomGiftId, BigDecimal payMoney, LiveGift gift);

    Long saveActivityGiftConsumptionRecord(Long userId, Long anchorId, Long recordId, Long activityId, Long activityGiftId, BigDecimal payMoney, LiveGift gift);

    PgPage<LiveActivityGiftUserVO> getActivityGiftLeaderboard(Long activity, LocalDateTime startTime, LocalDateTime endTime, PageDTO pageDTO);
}
