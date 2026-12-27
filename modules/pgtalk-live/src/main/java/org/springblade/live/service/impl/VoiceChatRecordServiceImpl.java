package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.live.dto.LeaderboardSearchDTO;
import org.springblade.im.live.entity.VoiceChatRecord;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.enums.LeaderboardSearchType;
import org.springblade.im.live.enums.VoiceChatType;
import org.springblade.im.live.enums.VoiceOrderStatus;
import org.springblade.im.live.vo.LeaderboardVO;
import org.springblade.im.live.vo.VoiceChatRecordVO;
import org.springblade.im.mapper.VoiceChatRecordMapper;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.service.VoiceChatRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 声聊记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
@Service
public class VoiceChatRecordServiceImpl extends ServiceImpl<VoiceChatRecordMapper, VoiceChatRecord> implements VoiceChatRecordService {

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public List<Long> getUserList(Long voiceChatUserId) {
        List<VoiceChatRecord> list = baseMapper.selectList(new QueryWrapper<>(new VoiceChatRecord().setVoiceUserId(voiceChatUserId)));
        return list.stream().map(VoiceChatRecord::getUserId).collect(Collectors.toList());
    }

    @Override
    public VoiceChatRecord createRecord(Long userId, VoiceChatUser voiceChatUser, Integer chatType) {
        return createRecord(userId, voiceChatUser, chatType, VoiceOrderStatus.INIT.value, BigDecimal.ZERO);
    }

    @Override
    public VoiceChatRecord createRecord(Long userId, VoiceChatUser voiceChatUser, Integer chatType, Integer orderStatus, BigDecimal consumeMoney) {
        String orderNumber = IdWorker.getIdStr();
        VoiceChatRecord record = new VoiceChatRecord();
        record.setUserId(userId);
		record.setVoiceUserId(voiceChatUser.getUserId());
        record.setCreateTime(LocalDateTime.now());
        record.setOrderStatus(orderStatus);
        record.setOrderNumber(orderNumber);
        record.setChatType(chatType);
        record.setConsumptionMoney(consumeMoney);
        if (chatType == VoiceChatType.VIDEO.value) {
            record.setPrice(voiceChatUser.getVideoPrice());
        } else if (chatType == VoiceChatType.AUDIO.value) {
            record.setPrice(voiceChatUser.getAudioPrice());
        } else if (chatType == VoiceChatType.TEXT.value) {
            record.setPrice(voiceChatUser.getTextPrice());
            record.setStartTime(LocalDateTime.now());
            record.setEndTime(LocalDateTime.now());
        }
        save(record);
        return record;
    }

    @Override
    public VoiceChatRecord getByOrderNumber(String orderNumber) {
        return this.lambdaQuery().eq(VoiceChatRecord::getOrderNumber, orderNumber).one();
    }

    @Override
    public boolean updateRecord(LocalDateTime now, VoiceChatRecord record, BigDecimal consumeMoney) {
        record.setEndTime(now);
        record.setConsumptionMoney(consumeMoney);
        record.setOrderStatus(VoiceOrderStatus.END.value);
        return updateById(record);
    }

    @Override
    public List<VoiceChatRecord> getChatRecord(Long userId, Long voiceUserId) {
        return baseMapper.selectList(new QueryWrapper<>(new VoiceChatRecord().setUserId(userId).setVoiceUserId(voiceUserId)).orderByDesc("end_time"));
    }

    @Override
    public int getChatRecordCount(Long userId, Long voiceUserId) {
        Integer count = baseMapper.selectCount(new QueryWrapper<>(new VoiceChatRecord().setUserId(userId).setVoiceUserId(voiceUserId).setOrderStatus(VoiceOrderStatus.END.value)));
        return count != null ? count : 0;
    }

    @Override
    public List<Map<String, Object>> getVoiceChatRecordGroup(Long userId, PageDTO pageDTO) {
        IPage<Map<String, Object>> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
        List<Map<String, Object>> list = baseMapper.selectVoiceChatRecordGroup(page, userId);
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

        List<VoiceChatRecordVO> voiceChatRecordList = getVoiceChatRecordList(userId, begTime, endTime);
        for (Map<String, Object> map : list) {
            begTime = format(map.get("liveTime").toString());
            endTime = begTime.plusMonths(1).with(TemporalAdjusters.firstDayOfMonth());
            List<Map<String, Object>> userLiveRoomRecord = new ArrayList<>();
            for (VoiceChatRecordVO chatRecord : voiceChatRecordList) {
                if ((chatRecord.getCreateTime().isAfter(begTime) || chatRecord.getCreateTime().isEqual(begTime)) && chatRecord.getCreateTime().isBefore(endTime)) {
                    Map<String, Object> data = new HashMap<>();
                    data.put("liveTime", chatRecord.getCreateTime().format(dateTimeFormatter));
                    data.put("title", chatRecord.getNickName());
                    BigDecimal consumptionMoney = chatRecord.getConsumptionMoney();
                    data.put("income", consumptionMoney);
                    data.put("liveRecordId", chatRecord.getId());
                    data.put("orderNumber", chatRecord.getOrderNumber());
                    data.put("chatType", chatRecord.getChatType());
                    userLiveRoomRecord.add(data);
                }
            }
            map.put("record", userLiveRoomRecord);
        }
        return list;
    }

    @Override
    public BigDecimal statisticsTotalIncome(Long userId) {
        BigDecimal total = baseMapper.selectTotalInCome(userId);
        if (total == null) {
            total = BigDecimal.ZERO;
        }
        return total;
    }

    @Override
    public boolean hasRecords(long userId, int chatType) {
        VoiceChatRecord record = baseMapper.selectOne(
                new QueryWrapper<>(new VoiceChatRecord()
                        .setUserId(userId)
                        .setOrderStatus(VoiceOrderStatus.END.value)
                        .setChatType(chatType))
                        .gt("price", BigDecimal.ZERO)
                        .last("limit 1"));
        return record != null;
    }

    private LocalDateTime format(String time) {
        time = time + "-01 00:00:00";
        return LocalDateTime.parse(time, dateTimeFormatter);
    }

    private List<VoiceChatRecordVO> getVoiceChatRecordList(Long userId, LocalDateTime begDateTime, LocalDateTime endDataTime) {
        return baseMapper.selectVoiceChatRecordList(userId, begDateTime, endDataTime);
    }

    @Override
	public Result<List<LeaderboardVO>> voiceChatLeaderboard(LeaderboardSearchDTO dto) {
		Integer searchType = Func.toInt(dto.getSearchType(), 1);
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
		dto.setStartTime(startTime.concat(" 00:00:00"));
		dto.setEndTime(endTime.concat(" 23:59:59"));
		return Result.createSuccessData(baseMapper.selectVoiceChatLeaderboard(dto));
	}

	@Override
	public Result<List<LeaderboardVO>> myLeaderboard(Long userId, PageDTO pageDTO) {
		IPage<LeaderboardVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return Result.createSuccessData(baseMapper.selectOneselfVoiceChatLeaderboard(page, userId));
	}
}
