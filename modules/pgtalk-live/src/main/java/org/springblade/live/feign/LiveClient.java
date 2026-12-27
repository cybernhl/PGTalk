package org.springblade.live.feign;

import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.mp.support.BladePage;
import org.springblade.core.tool.api.R;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.live.dto.LiveMessageSearchDTO;
import org.springblade.im.live.dto.LivingRoomDTO;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.feign.ILiveClient;
import org.springblade.im.live.vo.LiveMessageInfoVO;
import org.springblade.im.live.vo.LiveRoomRecordVO;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.cache.LiveCacheManager;
import org.springblade.live.config.live.LiveConfig;
import org.springblade.live.service.LiveClassifyService;
import org.springblade.live.service.LiveRoomRecordService;
import org.springblade.live.service.LiveRoomService;
import org.springblade.live.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Tyd
 * @date 2021/04/28 9:19
 */
@ApiIgnore()
@RestController
public class LiveClient implements ILiveClient {
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private LiveCacheManager liveCacheManager;
	@Autowired
	private LiveRoomRecordService liveRoomRecordService;
	@Autowired
	private LiveConfig liveConfig;
	@Autowired
	private LiveClassifyService liveClassifyService;
	@Autowired
	private LiveRoomService liveRoomService;

	@Override
	public void sendLiveAuditNotice(Long userId, Integer status, String failureReason, Integer messageType) {
		Long robotId = IMConstants.ROBOT_ID;
		ImUser robot = PGTalkUserCache.getImUser(robotId);
		ImMessage msg = msgFactory.liveNotice(robot, userId, status, failureReason, messageType);
		producerManger.sendForwardAndStoreMsg(msg, userId);
	}

	@Override
	public R updateAchievementValue() {

		List<LiveRoomRecordVO> threeDayList =
			liveRoomRecordService.getLiveRoomRecordList(null, 1, DateUtils.getStartTime(liveConfig.getContinueDays() + 1), DateUtils.getStartTime(0));

		Map<Long, List<LiveRoomRecord>> userMap = threeDayList.stream()
			.collect(Collectors.groupingBy(LiveRoomRecord::getUserId));

		Map<String,Integer> valueMap = new HashMap<>();

		LocalDateTime yesterdayTime = DateUtils.getStartTime(1);

		for (Map.Entry<Long,List<LiveRoomRecord>> entry: userMap.entrySet()) {
			String userId = entry.getKey().toString();
			List<LiveRoomRecord> roomRecords = entry.getValue();
			Set<LocalDateTime> threeTimes = new HashSet<>();
			Set<LocalDateTime> yesterdayTimes = new HashSet<>();

			for (LiveRoomRecord liveRoomRecord: roomRecords) {
				LocalDateTime localDateTime = DateUtils.getStartTime(liveRoomRecord.getCreateTime());
				if (liveRoomRecord.getFinishTime() != null) {
					Duration duration = Duration.between(liveRoomRecord.getCreateTime(),liveRoomRecord.getFinishTime());
					long minutes = duration.toMinutes();
					if (minutes >= liveConfig.getMinMinutes()) {
						threeTimes.add(localDateTime);
					}
				}
				yesterdayTimes.add(localDateTime);
			}
			if (threeTimes.size() >= liveConfig.getContinueDays()) {
				// 连续天数
				Integer value = valueMap.getOrDefault(userId, 0);
				int threeDayValue = liveConfig.getThreeDayValue();
				value += threeDayValue;
				valueMap.put(userId,value);
			}
			if (yesterdayTimes.contains(yesterdayTime)) {
				Integer value = valueMap.getOrDefault(userId, 0);
				int yesterdayValue = liveConfig.getYesterdayValue();
				value += yesterdayValue;
				valueMap.put(userId,value);
			}
		}
		if (valueMap.size() > 0) {
			// 刪除連續開播獎勵成就
			liveCacheManager.deleteAchievementValueAward();
			liveCacheManager.batchUpdateAchievementValue(valueMap);
		}

		return R.status(true);
	}

	@Override
	public R<List<Map<String,Object>>> getLiveClassifyType() {
		return R.data(liveClassifyService.liveClassify().getData());
	}

	@Override
	public R<BladePage<Map<String, Object>>> getLiveRoomOpenApi(LivingRoomDTO livingRoomDTO) {
		return R.data(BladePage.of(liveRoomService.getLiveRoomOpenApi(livingRoomDTO)));
	}

	@Override
	public R<BladePage<LiveMessageInfoVO>> getLiveMessageOpenApi(LiveMessageSearchDTO liveMessageSearchDTO) {
		return R.data(liveRoomRecordService.getLiveMessage(liveMessageSearchDTO));
	}
}
