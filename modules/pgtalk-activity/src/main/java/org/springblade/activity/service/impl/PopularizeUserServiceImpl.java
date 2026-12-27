package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.activity.service.IPopularizeActivityService;
import org.springblade.activity.service.PopularizeUserService;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.PopularizeActivity;
import org.springblade.im.activity.entity.PopularizeUser;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.group.feign.IGroupClient;
import org.springblade.im.mapper.PopularizeUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author Tyd
 * @date 2021/06/02 15:47
 */
@Service
public class PopularizeUserServiceImpl extends ServiceImpl<PopularizeUserMapper, PopularizeUser> implements PopularizeUserService {

	@Autowired
	private IPopularizeActivityService popularizeActivityService;
	@Autowired
	private IGroupClient groupClient;
	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Override
	public PopularizeUser getPopularizeUser(long userId) {
		PopularizeUser popularizeUser = new PopularizeUser();
		popularizeUser.setUserId(userId);
		return getOne(new QueryWrapper<>(popularizeUser));
	}

	@RedisLock(value = "CreatePopularizeUserLock:", param = "#userId")
	@Override
	@GlobalTransactional
	public Result createPopularizeUser(long userId) {
		//活動是否開啓
		PopularizeActivity popularizeActivity = popularizeActivityService.getPopularizeActivity(null);
		if (Func.isEmpty(popularizeActivity)) {
			return Result.createFail(TipConstant.ERROR);
		}
		//群主ID
		Long popGroupLordId = popularizeActivity.getPopGroupLordId();
		//群id
		Long popGroupId = popularizeActivity.getPopGroupId();
		//頭像
		String popheadUrl = popularizeActivity.getPopHeadUrl();
		//名字
		String popName = popularizeActivity.getPopName();
		//加入鐵粉計劃
		PopularizeUser one = getPopularizeUser(userId);
		if (one == null) {
			one = new PopularizeUser();
			one.setUserId(userId);
			one.setStatus(IsEnable.enabled.getCode());
			one.setPopularizeMoney(BigDecimal.ZERO);
			one.setPopularizeCount(0);
			one.setCreateTime(LocalDateTime.now());
			one.setUpdateTime(LocalDateTime.now());
			boolean save = save(one);
			if (save){
				asyncTaskExecutor.execute(() -> {
					Long groupId =Func.toLong(groupClient.inviteJoinGroupPopActivity(userId, popGroupLordId, popGroupId,popheadUrl,popName));
					if (groupId.equals(popGroupId)){
						return;
					}else {
						popularizeActivity.setPopGroupId(groupId);
						popularizeActivity.setPopHeadUrl(popheadUrl);
						popularizeActivity.setPopName(popName);
						popularizeActivityService.updateById(popularizeActivity);
					}
				});
			}else {
				return Result.createFail(TipConstant.ERROR);
			}
			return Result.data(popularizeActivity.getPopUpsImage());
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Override
	public BigDecimal getTotalPopularizeMoney() {
		QueryWrapper<PopularizeUser> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("IFNULL(sum(popularize_money),0) as total ");
		Map<String, Object> map = getMap(queryWrapper);
		return new BigDecimal(String.valueOf(map.get("total")));
	}
}
