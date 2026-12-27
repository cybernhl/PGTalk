package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.cache.live.LiveFansCacheManger;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.entity.LiveBlack;
import org.springblade.im.live.entity.LiveFans;
import org.springblade.im.mapper.LiveFansMapper;
import org.springblade.live.model.dto.FansDetailDTO;
import org.springblade.live.model.dto.SubscribeDTO;
import org.springblade.live.service.ILiveBlackService;
import org.springblade.live.service.LiveFansService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-20
 */
@Service
public class LiveFansServiceImpl extends ServiceImpl<LiveFansMapper, LiveFans> implements LiveFansService {

    @Autowired
    private LiveFansCacheManger liveFansCacheManger;
    @Autowired
	private ILiveBlackService liveBlackService;

    @Override
	@RedisLock(value = "LiveFansSubscribe:", param = "#userId")
    public Result subscribe(Long userId, SubscribeDTO subscribeDTO) {
        LiveFans liveFans = new LiveFans().setFansUserId(userId).setLiveUserId(subscribeDTO.getLiveUserId());
        LiveFans fans = baseMapper.selectOne(new QueryWrapper<>(liveFans));
        if (fans == null) {
            if (subscribeDTO.getSubscribe() == 0) {
                return Result.createSimpleSuccess(TipConstant.SUCCESS);
            }
            fans = liveFans;
        }
        boolean isSubscribe = subscribeDTO.getSubscribe() == 1;
        boolean isReceiveMsg = Objects.isNull(subscribeDTO.getReceiveMsg()) || subscribeDTO.getReceiveMsg() == 1;
        fans.setIsSubscribe(isSubscribe);
        fans.setIsReceiveMsg(isReceiveMsg);
        if (fans.getIsSubscribe()) {
            fans.setSubscribeTime(LocalDateTime.now());
        }
        boolean success = saveOrUpdate(fans);
        if (success) {
            if (isSubscribe && isReceiveMsg) {
                liveFansCacheManger.addLiveFans(subscribeDTO.getLiveUserId(), userId);
			} else {
				liveFansCacheManger.removeLiveFans(subscribeDTO.getLiveUserId(), userId);
			}
			if (isSubscribe){
				liveBlackService.removeBlack(userId,subscribeDTO.liveUserId);
			}
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Override
    public List<Map<String, Object>> getFansList(Long userId, PageDTO pageDTO) {
        IPage<Map<String, Object>> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
        return baseMapper.selectFansList(page, userId);
    }

    @Override
    public int getFansCount(FansDetailDTO fansDetailDTO) {
        return getFansCount(fansDetailDTO.getUserId(), null, null);
    }

    @Override
    public int getFansCount(Long userId, LocalDateTime begTime, LocalDateTime endTime) {
        Integer fansCount = baseMapper.selectFansCount(userId, begTime, endTime);
        fansCount = fansCount == null ? 0 : fansCount;
        return fansCount;
    }

    @Override
    public List<LiveFans> getSubscribeList(List<Long> liveUserIdList, Long fansUserId) {
        return baseMapper.selectSubscribeList(liveUserIdList, fansUserId);
    }

    @Override
    public int getSubscribe(Long liveUserId, Long fansUserId) {
        LiveFans fans = baseMapper.selectOne(new QueryWrapper<>(new LiveFans().setLiveUserId(liveUserId).setFansUserId(fansUserId)));
        if (fans == null) {
            return 0;
        }
        return fans.getIsSubscribe() ? 1 : 0;
    }

    @Override
    public List<Long> getFansUserIdList(long liveUserId) {
        List<LiveFans> liveFansList = baseMapper.selectList(new QueryWrapper<>(new LiveFans().setLiveUserId(liveUserId).setIsSubscribe(true)));
        return liveFansList.stream().map(LiveFans::getFansUserId).collect(Collectors.toList());
    }
}
