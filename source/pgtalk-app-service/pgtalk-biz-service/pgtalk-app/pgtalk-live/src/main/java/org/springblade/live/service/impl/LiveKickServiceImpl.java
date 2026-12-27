package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.entity.LiveKick;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.mapper.LiveKickMapper;
import org.springblade.live.cache.LiveRobotCacheManager;
import org.springblade.live.config.agora.AgoraUtil;
import org.springblade.live.model.dto.OperatorDTO;
import org.springblade.live.model.enums.LiveUserType;
import org.springblade.live.sender.FanoutSender;
import org.springblade.live.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 直播踢人 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-19
 */
@Service
public class LiveKickServiceImpl extends ServiceImpl<LiveKickMapper, LiveKick> implements LiveKickService {

    @Autowired
    private LiveUserService liveUserService;

    @Autowired
    private AgoraUtil agoraUtil;

	@Autowired
	private ILiveRoomAdminService liveRoomAdminService;

	@Autowired
	private LiveRobotCacheManager liveRobotCacheManager;

	@Autowired
	private LiveRoomRecordService liveRoomRecordService;

	@Autowired
	private FanoutSender fanoutSender;

	@Autowired
	private LiveRoomService liveRoomService;

    @Override
    public boolean isKick(Long userId, Long anchorId) {
        return this.count(Wrappers.<LiveKick>lambdaQuery().eq(LiveKick::getUserId, userId).eq(LiveKick::getAnchorId, anchorId)) > 0;
    }

    public LiveKick kickRecord(Long userId, Long anchorId) {
        return this.getOne(Wrappers.<LiveKick>lambdaQuery().eq(LiveKick::getUserId, userId).eq(LiveKick::getAnchorId, anchorId));
    }

    @Override
    public Result kick(Long userId, OperatorDTO dto) {
		if (LiveUserType.isAnchor(dto.getUserType())) {
			LiveUser anchor = liveUserService.getAnchorUser(userId);
			if (Func.isEmpty(anchor)) {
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
        LiveKick kick = kickRecord(dto.getDestId(), dto.getAnchorId());
        if (Func.isNotEmpty(kick)) {
            return Result.createFail(TipConstant.DO_NOT_APPLY_AGAIN);
        }
        String kicking = agoraUtil.kicking(dto.getDestId(), dto.getAnchorId(), 0);
        if (StringUtils.isBlank(kicking)) {
            return Result.createFail(TipConstant.ERROR);
        }
        LiveKick liveKick = new LiveKick();
        liveKick.setUserId(dto.getDestId());
        liveKick.setAnchorId(dto.getAnchorId());
        liveKick.setOperatorId(userId);
        liveKick.setRuleId(kicking);
        liveKick.setCreateTime(LocalDateTime.now());
		boolean save = this.save(liveKick);
		if (save) {
			if (LiveUserType.isAnchor(dto.getUserType())) {
				liveRoomAdminService.deleteLiveAdmin(dto.getDestId(), userId);
			}
			if (liveRobotCacheManager.isRobotActor(dto.getAnchorId(), dto.getDestId())) {
				// 結束機器人劇本任務
				Long recordId = liveRoomRecordService.getLastLiveRoomRecordId(dto.getAnchorId());
				fanoutSender.sendLiveRobotStopTaskMsg(userId, recordId, true);
			}
			liveRoomService.updateAchievementValue(dto.getAnchorId(), dto.getDestId(), 1);
		}
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }

    @Override
    public Result cancelKicking(Long userId, OperatorDTO dto) {
		if (LiveUserType.isAnchor(dto.getUserType())) {
			LiveUser anchor = liveUserService.getAnchorUser(userId);
			if (Func.isEmpty(anchor)) {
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
		LiveKick kick = kickRecord(dto.getDestId(), dto.getAnchorId());
        if (Func.isEmpty(kick)) {
            return Result.createFail(TipConstant.ERROR);
        }
        agoraUtil.cancelKicking(kick.getRuleId());
        this.removeById(kick.getId());
        return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }


    @Override
    public Result getBlackList(Long userId, OperatorDTO dto) {
        return Result.createSuccessData(this.baseMapper.getBlackList(new Page<>(dto.getPageNo(), dto.getPageSize()), userId));
    }

	@Override
	public Set<Long> getLiveRoomBlackList(Long anchorId) {
		return this.lambdaQuery().eq(LiveKick::getAnchorId, anchorId).list().parallelStream().map(LiveKick::getUserId).collect(Collectors.toSet());
	}
}
