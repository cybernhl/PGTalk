package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.entity.LiveMute;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.mapper.LiveMuteMapper;
import org.springblade.live.cache.LiveRobotCacheManager;
import org.springblade.live.model.dto.OperatorDTO;
import org.springblade.live.model.enums.LiveUserType;
import org.springblade.live.sender.FanoutSender;
import org.springblade.live.service.ILiveRoomAdminService;
import org.springblade.live.service.LiveMuteService;
import org.springblade.live.service.LiveRoomRecordService;
import org.springblade.live.service.LiveUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 直播禁言 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-19
 */
@Service
public class LiveMuteServiceImpl extends ServiceImpl<LiveMuteMapper, LiveMute> implements LiveMuteService {

    @Autowired
    private LiveUserService liveUserService;

	@Autowired
	private ILiveRoomAdminService liveRoomAdminService;

	@Autowired
	private LiveRobotCacheManager liveRobotCacheManager;

	@Autowired
	private LiveRoomRecordService liveRoomRecordService;

	@Autowired
	private FanoutSender fanoutSender;

    @Override
    public boolean isMute(Long userId, Long anchorId) {
        return this.count(Wrappers.<LiveMute>lambdaQuery().eq(LiveMute::getUserId, userId).eq(LiveMute::getAnchorId, anchorId)) > 0;
    }

    public LiveMute muteRecord(Long userId, Long anchorId) {
        return this.getOne(Wrappers.<LiveMute>lambdaQuery().eq(LiveMute::getUserId, userId).eq(LiveMute::getAnchorId, anchorId));
    }

    @Override
    public Result mute(Long userId, OperatorDTO dto) {
		if (LiveUserType.isAnchor(dto.getUserType())) {
			LiveUser anchor = liveUserService.getAnchorUser(userId);
			if (Objects.isNull(anchor)) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			dto.setAnchorId(userId);
		} else {
			if (!liveRoomAdminService.isLiveAdmin(userId, dto.getAnchorId())) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			if (liveRoomAdminService.isLiveAdmin(dto.getDestId(), dto.getAnchorId())) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			if (dto.getDestId().equals(dto.getAnchorId())) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
		}
        LiveMute mute = muteRecord(dto.getDestId(), dto.getAnchorId());
        if (Func.isNotEmpty(mute)) {
            return Result.createFail(TipConstant.DO_NOT_APPLY_AGAIN);
        }
        LiveMute liveMute = new LiveMute();
        liveMute.setUserId(dto.getDestId());
        liveMute.setAnchorId(dto.getAnchorId());
        liveMute.setOperatorId(userId);
        liveMute.setCreateTime(LocalDateTime.now());
		boolean save = this.save(liveMute);
		if (save) {
			if (liveRobotCacheManager.isRobotActor(dto.getAnchorId(), dto.getDestId())) {
				// 結束機器人劇本任務
				Long recordId = liveRoomRecordService.getLastLiveRoomRecordId(dto.getAnchorId());
				fanoutSender.sendLiveRobotStopTaskMsg(userId, recordId, true);
			}
		}
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }

    @Override
    public Result cancelMute(Long userId, OperatorDTO dto) {
		if (LiveUserType.isAnchor(dto.getUserType())) {
			LiveUser anchor = liveUserService.getAnchorUser(userId);
			if (Objects.isNull(anchor)) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			dto.setAnchorId(userId);
		} else {
			if (!liveRoomAdminService.isLiveAdmin(userId, dto.getAnchorId())) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			if (liveRoomAdminService.isLiveAdmin(dto.getDestId(), dto.getAnchorId())) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
		}
		LiveMute mute = muteRecord(dto.getDestId(), dto.getAnchorId());
		if (Func.isEmpty(mute)) {
			return Result.createFail(TipConstant.ERROR);
		}
        this.removeById(mute.getId());
        return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }

    @Override
    public List<Long> batchGetLiveMute(List<String> userIdList, Long anchorId) {
        return baseMapper.selectLiveMute(userIdList, anchorId);
    }

	@Override
	public List<Long> getLiveRoomMuteList(Long anchorId) {
		return this.lambdaQuery().eq(LiveMute::getAnchorId, anchorId).list().parallelStream().map(LiveMute::getUserId).collect(Collectors.toList());
	}
}
