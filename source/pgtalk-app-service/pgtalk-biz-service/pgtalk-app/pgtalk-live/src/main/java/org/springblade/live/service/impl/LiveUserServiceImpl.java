package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.live.dto.LiveUserDTO;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.live.enums.AuditStatus;
import org.springblade.im.live.enums.UserStatus;
import org.springblade.im.mapper.LiveUserMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.service.LiveRoomService;
import org.springblade.live.service.LiveUserService;
import org.springblade.live.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 主播 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
@Service
public class LiveUserServiceImpl extends ServiceImpl<LiveUserMapper, LiveUser> implements LiveUserService {

    @Autowired
    private LiveRoomService liveRoomService;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;

    @Override
    public boolean saveLiveUser(Long userId, LiveUserDTO liveUser) {
        LiveUser user = baseMapper.selectOne(new QueryWrapper<>(new LiveUser().setUserId(userId)));
        if (user != null && user.getAuditStatus() != AuditStatus.ERROR.getCode()) {
            return false;
        }
        if (user == null) {
            user = new LiveUser();
        }
        user.setUserId(userId);
        user.setUserName(liveUser.getUserName());
        user.setIntroduction(liveUser.getIntroduction());
        user.setTelephone(liveUser.getTelephone());
        user.setFacebookUrl(liveUser.getFacebookUrl());
        user.setYoutubeUrl(liveUser.getYoutubeUrl());
        user.setInstagramUrl(liveUser.getInstagramUrl());
        user.setOtherSocialUrl(liveUser.getOtherSocialUrl());
        user.setLiveAudio(liveUser.getLiveAudio());
        user.setLiveUrl(liveUser.getLiveUrl());
		user.setAgentId(0L);
		user.setHandlingFee(new BigDecimal("80"));
		LocalDateTime now = LocalDateTime.now();
		user.setCreateTime(now);
        user.setAuditTime(now);
        user.setAuditStatus(AuditStatus.SUCCESS.getCode());
		boolean saveOrUpdate = this.saveOrUpdate(user);
		if (saveOrUpdate) {
			LiveRoom liveRoom = liveRoomService.getOne(Wrappers.<LiveRoom>lambdaQuery().eq(LiveRoom::getUserId, userId));
			if (Func.isEmpty(liveRoom)) {
				liveRoom = new LiveRoom();
				liveRoom.setUserStatus(UserStatus.NORMAL.getStatus());
				liveRoom.setUserId(user.getUserId());
				liveRoom.setUserName(user.getUserName());
				liveRoom.setCreateTime(now);
				liveRoom.setUpdateTime(now);
				liveRoomService.save(liveRoom);
			}
			Long robotId = IMConstants.ROBOT_ID;
			ImUser robot = PGTalkUserCache.getImUser(robotId);
			ImMessage msg = msgFactory.liveNotice(robot, userId, AuditStatus.SUCCESS.getCode(), "", IMConstants.MSG_TYPE_LIVE_AUDIT_ERROR);
			producerManger.sendForwardAndStoreMsg(msg, userId);
		}
		return saveOrUpdate;
    }

    @Override
    public Result getAuditStatus(Long userId) {
        LiveUser liveUser = baseMapper.selectOne(new QueryWrapper<>(new LiveUser().setUserId(userId)));
        if (liveUser == null) {
            return Result.createSuccessData(AuditStatus.NO_SUBMIT.getCode());
        }
        int status = liveUser.getAuditStatus();
        return Result.createSuccessData(status);
    }

    /**
     * 获取主播用户
     * @param userId
     * @return
     */
    @Override
    public LiveUser getAnchorUser(Long userId) {
       return this.lambdaQuery().eq(LiveUser::getUserId, userId).eq(LiveUser::getAuditStatus, AuditStatus.SUCCESS.getCode()).one();
    }

    @Override
    public int getLiveUserStatus(Long userId) {
        LiveRoom liveRoom =  liveRoomService.getOne(new QueryWrapper<>(new LiveRoom().setUserId(userId)));
        if (liveRoom == null) {
            return -1;
        }
        return liveRoom.getUserStatus();
    }
}
