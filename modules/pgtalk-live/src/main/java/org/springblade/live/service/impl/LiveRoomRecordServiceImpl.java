package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.model.MongoPage;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.mp.support.BladePage;
import org.springblade.core.tool.utils.Base64Util;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.live.dto.LiveMessageSearchDTO;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.enums.LeaderboardSearchType;
import org.springblade.im.live.enums.LiveCurrencyType;
import org.springblade.im.live.enums.LiveMessageType;
import org.springblade.im.live.vo.LiveCustomizeContentVO;
import org.springblade.im.live.vo.LiveMessageInfoVO;
import org.springblade.im.live.vo.LivePlaybackRecordVO;
import org.springblade.im.live.vo.LiveRoomRecordVO;
import org.springblade.im.mapper.LiveRoomRecordMapper;
import org.springblade.live.cache.LiveCacheManager;
import org.springblade.live.config.ShortUrlProperties;
import org.springblade.live.service.LiveConsumptionRecordService;
import org.springblade.live.service.LiveRoomRecordService;
import org.springblade.live.shorturl.AbstractShortUrlService;
import org.springblade.mongo.model.document.LiveMessageVO;
import org.springblade.mongo.model.utils.MongodbUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 直播记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-20
 */
@Slf4j
@Service
public class LiveRoomRecordServiceImpl extends ServiceImpl<LiveRoomRecordMapper, LiveRoomRecord> implements LiveRoomRecordService {

    @Autowired
    private LiveConsumptionRecordService liveConsumptionRecordService;
    @Autowired
    private LiveCacheManager liveCacheManager;

	@Autowired
	private AbstractShortUrlService shortUrlService;

	@Autowired
	private ShortUrlProperties properties;

	@Autowired
	private MongoTemplate mongoTemplate;

	private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public long saveRecord(LiveRoom liveRoom) {
        LiveRoomRecord liveRoomRecord = new LiveRoomRecord()
                .setRoomId(liveRoom.getId())
                .setUserId(liveRoom.getUserId())
                .setUserName(liveRoom.getUserName())
                .setTotalViewer(liveRoom.getTotalViewer())
                .setLiveClassifyId(liveRoom.getLiveClassifyId())
                .setRoomType(liveRoom.getRoomType())
                .setBgImg(liveRoom.getBgImg())
                .setTitle(liveRoom.getTitle())
                .setPayMoney(BigDecimal.ZERO)
                .setCreateTime(liveRoom.getCreateTime());
        boolean success = save(liveRoomRecord);
        liveCacheManager.setLastLiveRecord(liveRoom.getUserId(), liveRoomRecord.getId());
        return success ? liveRoomRecord.getId() : 0;
    }

    @Override
    public LiveRoomRecord updateRecord(LiveRoom liveRoom, Long achievementValue, int audienceCount) {
        LiveRoomRecord liveRoomRecord = getLastLiveRoomRecord(liveRoom, false);
        if (Objects.isNull(liveRoomRecord)) {
            log.info("liveRoomRecord为空：{}", liveRoom);
            return null;
        }
        liveRoomRecord.setFinishTime(LocalDateTime.now());
        liveRoomRecord.setIsFinish(true);
		// TODO PGP已廢棄
//        BigDecimal consumptionMoney = liveConsumptionRecordService.statisticsTotalIncome(liveRoom.getUserId(), liveRoomRecord.getId(), null, LiveCurrencyType.PGP.getCode());
        liveRoomRecord.setConsumptionMoney(BigDecimal.ZERO);
		BigDecimal consumptionDiamond = liveConsumptionRecordService.statisticsTotalIncome(liveRoom.getUserId(), liveRoomRecord.getId(), null, LiveCurrencyType.钻石.getCode());
        liveRoomRecord.setConsumptionDiamond(consumptionDiamond);
        Integer userCount = liveConsumptionRecordService.statisticsUserCount(liveRoom.getUserId(), liveRoomRecord.getId());
        liveRoomRecord.setConsumptionUserCount(userCount);
        BigDecimal payMoney = liveConsumptionRecordService.statisticsSumEnterRoomByRecordId(liveRoomRecord.getId());
        liveRoomRecord.setPayMoney(payMoney);
        liveRoomRecord.setTotalViewer(achievementValue);
        liveRoomRecord.setAudienceCount(audienceCount);
        boolean success = updateById(liveRoomRecord);
        return success ? liveRoomRecord : null;
    }

    @Override
    public List<LiveRoomRecordVO> getLiveRoomRecordList(Long userId, Integer type, LocalDateTime begDateTime, LocalDateTime endDataTime) {
        return baseMapper.selectLiveRoomRecordList(userId, type, begDateTime, endDataTime);
    }

    @Override
    public List<Map<String, Object>> getLiveRoomRecordGroup(Long userId, Integer type, PageDTO pageDTO) {
        IPage<Map<String, Object>> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		List<Map<String, Object>> list = baseMapper.selectLiveRoomRecordGroup(page, userId, type);
        if (list.size() == 0) {
            return list;
        }
        Map<String, Object> last = list.get(0);
        LocalDateTime endTime = format(last.get("liveTime").toString()).plusMonths(1).with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime begTime = null;
        if (list.size() == 1) {
            begTime = endTime.minusMonths(1);
        } else {
            begTime = format(list.get(list.size() - 1).get("liveTime").toString());
        }

        List<LiveRoomRecordVO> liveRoomRecords = getLiveRoomRecordList(userId, type, begTime, endTime);
        for (Map<String, Object> map : list) {
            begTime = format(map.get("liveTime").toString());
            endTime = begTime.plusMonths(1).with(TemporalAdjusters.firstDayOfMonth());
            List<Map<String, Object>> userLiveRoomRecord = new ArrayList<>();
            for (LiveRoomRecordVO liveRoomRecord : liveRoomRecords) {
                if ((liveRoomRecord.getCreateTime().isAfter(begTime) || liveRoomRecord.getCreateTime().isEqual(begTime)) && liveRoomRecord.getCreateTime().isBefore(endTime)) {
                    Map<String, Object> data = new HashMap<>();
                    data.put("liveTime", liveRoomRecord.getCreateTime().format(dateTimeFormatter));
                    data.put("finishTime", Objects.isNull(liveRoomRecord.getFinishTime())?"-":liveRoomRecord.getFinishTime().format(dateTimeFormatter));
					data.put("openMinute", liveRoomRecord.getOpenMinute());
					data.put("title", liveRoomRecord.getTitle());
                    BigDecimal consumptionMoney = liveRoomRecord.getConsumptionMoney();
                    data.put("income", consumptionMoney);
                    data.put("liveRecordId", liveRoomRecord.getId());
                    data.put("diamond",liveRoomRecord.getConsumptionDiamond());
                    userLiveRoomRecord.add(data);
                }
            }
            map.put("record", userLiveRoomRecord);
        }
        return list;
    }

    private LocalDateTime format(String time) {
        time = time + "-01 00:00:00";
        return LocalDateTime.parse(time, dateTimeFormatter);
    }

    @Override
    public LiveRoomRecord getLastLiveRoomRecord(LiveRoom liveRoom, Boolean isFinish) {
		return this.lambdaQuery()
			.eq(Func.isNotEmpty(liveRoom.getId()), LiveRoomRecord::getRoomId, liveRoom.getId())
			.eq(Func.isNotEmpty(liveRoom.getUserId()), LiveRoomRecord::getUserId, liveRoom.getUserId())
			.eq(Func.isNotEmpty(isFinish), LiveRoomRecord::getIsFinish, isFinish)
			.orderByDesc(LiveRoomRecord::getId).last("LIMIT 1").one();
    }

	@Override
	public Long getLastFinishLiveRoomRecord(Long anchorId) {
		return this.lambdaQuery()
			.eq(LiveRoomRecord::getUserId, anchorId)
			.eq(LiveRoomRecord::getIsFinish, 1)
			.orderByDesc(LiveRoomRecord::getId)
			.last("Limit 1").oneOpt().map(LiveRoomRecord::getId).orElse(0L);
	}

    @Override
    public LiveRoomRecord getLastLiveRoomRecord(Long anchorId) {
		return this.lambdaQuery()
			.eq(LiveRoomRecord::getUserId, anchorId)
			.eq(LiveRoomRecord::getIsFinish, false)
			.orderByDesc(LiveRoomRecord::getId).last("LIMIT 1").one();
    }

    @Override
    public Long getLastLiveRoomRecordId(Long anchorId) {
        Long lastLiveRecordId = liveCacheManager.getLastLiveRecord(anchorId);
        if (lastLiveRecordId == null || lastLiveRecordId == 0) {
            LiveRoomRecord liveRoomRecord = baseMapper.selectOne(new QueryWrapper<>(new LiveRoomRecord().setUserId(anchorId)).orderByDesc("id").last("LIMIT 1"));
            if (liveRoomRecord != null) {
                return liveRoomRecord.getId();
            }
        }
        return lastLiveRecordId == null ? 0L : lastLiveRecordId;
    }

    @Override
    public List<Long> selectLiveRoomRecord(List<Long> userIdList) {
        return baseMapper.getLiveRoomRoomRecord(userIdList);
    }

	@Override
	public Result generateLiveShareAddress(Map<String, String> params) {
		String liveId = params.get("liveId");
		LiveRoomRecord liveRoomRecord;
		if (Func.isBlank(liveId)) {
			liveRoomRecord = getLastLiveRoomRecord(Func.toLong(params.getOrDefault("anchorId", "0")));
		} else {
			liveRoomRecord = this.getById(liveId);
		}
		if (Func.isNotEmpty(liveRoomRecord) && Func.isNotBlank(liveRoomRecord.getShareLiveUrl())) {
			return Result.data(liveRoomRecord.getShareLiveUrl());
		}
		String json = Func.toJson(params);
		String encodeUrlSafe = Base64Util.encodeUrlSafe(json);
		String longUrl = properties.getHost() + "/pgTalk-live/live/liveSharing/" + encodeUrlSafe;
		String shortCode = shortUrlService.getShortCode(longUrl);
		String shortRedirectUrl = properties.getHost() + properties.getMatchPath() + shortCode;
		if (Func.isNotEmpty(liveRoomRecord)) {
			liveRoomRecord.setShareLiveUrl(shortRedirectUrl);
			this.updateById(liveRoomRecord);
		}
		return Result.data(shortRedirectUrl);
	}

	@Override
	public List<LiveCustomizeContentVO> getAnchorAchievementValueList(Long userId, Integer searchType, boolean isOpenLivePriority, Integer pageSize, Long liveClassifyId) {
		LeaderboardSearchType leaderboardSearchType = LeaderboardSearchType.getEnumByCode(searchType);
		Date now = DateUtils.now();
		String startTime = "";
		String endTime = "";
		switch (leaderboardSearchType) {
			case DAY:
				String date = DateUtils.formatDate(now);
				startTime = date;
				endTime = date;
				break;
			case WEEK:
				String firstAndLastOfWeek = DateUtils.getFirstAndLastOfWeek(now, DateUtils.DATE_PATTERN);
				String[] week = Func.split(firstAndLastOfWeek, "_");
				startTime = week[0];
				endTime = week[1];
				break;
			case MONTH:
				String firstAndLastOfMonth = DateUtils.getFirstAndLastOfMonth(now, DateUtils.DATE_PATTERN);
				String[] month = Func.split(firstAndLastOfMonth, "_");
				startTime = month[0];
				endTime = month[1];
				break;
		}
		startTime = startTime.concat(" 00:00:00");
		endTime = endTime.concat(" 23:59:59");
		return baseMapper.getAnchorAchievementValueList(userId, isOpenLivePriority, startTime, endTime, pageSize, liveClassifyId);
	}

	@Override
	public BladePage<LiveMessageInfoVO> getLiveMessage(LiveMessageSearchDTO dto) {
		Long anchorId = dto.getAnchorId();
		Integer pageNo = dto.getPageNo();
		Integer pageSize = dto.getPageSize();
		String keyword = dto.getKeyword();
		Long beginTime = dto.getBeginTime();
		Long endTime = dto.getEndTime();
		if (pageSize > 100) {
			pageSize = 100;
		}
		MongoPage page = new MongoPage();
		page.setPageNo(pageNo);
		page.setPageSize(pageSize);
		BladePage<LiveMessageInfoVO> bladePage = new BladePage<>();
		bladePage.setCurrent(pageNo);
		bladePage.setSize(pageSize);
		bladePage.setTotal(0);
		if (anchorId == 0) {
			return bladePage;
		}
		Criteria criteria = Criteria.where("destId").is(anchorId).and("messageType").is(LiveMessageType.Chat.getMessageType());
		if (StringUtils.isNotBlank(keyword)) {
			String regex = ".*?" + MongodbUtil.escapeExprSpecialWord(keyword) + ".*";
			criteria.and("content").regex(regex);
		}
		if (beginTime > 0 && endTime > 0) {
			criteria.andOperator(Criteria.where("sendTime").gte(beginTime), Criteria.where("sendTime").lte(endTime));
		} else if (beginTime > 0) {
			criteria.and("sendTime").gte(beginTime);
		} else if (endTime > 0) {
			criteria.and("sendTime").lte(endTime);
		}
		Query query = Query.query(criteria);
		long total = mongoTemplate.count(query, LiveMessageVO.class);
		query.with(Sort.by(Sort.Direction.ASC, "sendTime"));
		query.skip(page.getSkip()).limit(page.getPageSize());
		List<LiveMessageVO> list = mongoTemplate.find(query, LiveMessageVO.class);
		bladePage.setRecords(list.stream().map(item -> new LiveMessageInfoVO(item.getFromId(), item.getFromName(), item.getHeadUrl(), item.getContent(), item.getSendTime())).collect(Collectors.toList()));
		bladePage.setTotal(total);
		return bladePage;
	}

	@Override
	public PgPage<LivePlaybackRecordVO> getLivePlaybackRecord(Long userId, PageDTO pageDTO) {
		IPage<LivePlaybackRecordVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		List<LivePlaybackRecordVO> livePlaybackRecord = baseMapper.getLivePlaybackRecord(page, Wrappers.<LiveRoomRecord>lambdaQuery()
			.eq(LiveRoomRecord::getUserId, userId)
			.isNotNull(LiveRoomRecord::getRecordingUrl)
			.eq(LiveRoomRecord::getIsFinish, true)
			.orderByDesc(LiveRoomRecord::getCreateTime));
		page.setRecords(livePlaybackRecord);
		return PgPage.of(page);
	}

}
