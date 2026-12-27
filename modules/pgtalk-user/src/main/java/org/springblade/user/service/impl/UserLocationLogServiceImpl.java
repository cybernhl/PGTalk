package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.springblade.common.constant.RedisLockDefaultConstant;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.tool.utils.Exceptions;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.UserLocationLogMapper;
import org.springblade.im.user.entity.UserLocationLog;
import org.springblade.user.cache.BusinessCacheManager;
import org.springblade.user.cache.UserCacheManager;
import org.springblade.im.user.dto.NearbyBusinessSearchDTO;
import org.springblade.user.service.BusinessService;
import org.springblade.user.service.UserLocationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
@Service
public class UserLocationLogServiceImpl extends ServiceImpl<UserLocationLogMapper, UserLocationLog> implements UserLocationLogService {

    @Autowired
    private UserCacheManager userCacheManager;

    @Autowired
    private BusinessService businessService;

	@Autowired
	private RedisLockClient redisLockClient;

	@Autowired
	private BusinessCacheManager businessCacheManager;

    /**
     * 附近的人
     *
     * @param userId
     * @param longitude
     * @param latitude
     * @param sex
     * @param pageNo
     * @return
     */
    @Override
    public Result peopleNearby(Long userId, Double longitude, Double latitude, String sex, Integer pageNo) {
		if (Func.isEmpty(longitude) || Func.isEmpty(latitude) || longitude == 0 || latitude == 0) {
			return Result.createFail(TipConstant.OPEN_LOCATION);
		}
        List<Long> memberIds = userCacheManager.getUserGeo(userId, longitude, latitude);
        // 刷新定位
        userCacheManager.updateGeo(userId, longitude, latitude);
        refreshPositioning(userId, longitude, latitude);
        if (memberIds.size() == 0) {
            PgPage page = new PgPage();
            page.setPageNo(pageNo);
            page.setPageSize(10);
            page.setList(Lists.newArrayList());
            return Result.createSuccessData(page);
        }
        return Result.createSuccessData(PgPage.of(findPeopleNearby(pageNo, sex, memberIds,userId)));
    }

    @Override
    public IPage findPeopleNearby(Integer pageNo, String sex, List<Long> memberIds, Long userId) {
        IPage<Map<String, Object>> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page(pageNo, 20);
        QueryWrapper<UserLocationLog> queryWrapper = Wrappers.<UserLocationLog>query()
                .gt("expire_time", DateTime.now().toString(DateUtils.DATE_TIME_PATTERN))
                .in("us.user_id", memberIds)
				.ne("u.id", userId)
				.eq("u.isdelete", YesNoEnum.否.getCode())
                .and(StringUtils.equals(sex, "女"), item -> item.eq("sex", sex).or().isNotNull("sex"))
                .and(StringUtils.isNotBlank(sex), item -> item.eq("sex", sex));
        List<Map<String,Object>> list = baseMapper.selectUserLocationList(page,userId,queryWrapper);
        for (Map<String,Object> map: list) {
            long createrId = Long.parseLong(map.getOrDefault("createrId",0).toString());
            int isFriend = Integer.parseInt(map.getOrDefault("isFriend", 0).toString());
            if (createrId == userId && isFriend == 0) {
                map.put("isFriend",2);
            } else {
                map.putIfAbsent("isFriend",0);
            }
            map.remove("createrId");
        }
        return page.setRecords(list);
    }

    private UserLocationLog getUserLocation(Long userId) {
        return this.lambdaQuery().eq(UserLocationLog::getUserId, userId).one();
    }

    /**
     * 刷新定位
     *
     * @param userId
     * @param longitude
     * @param latitude
     */
    @Override
    public void refreshPositioning(Long userId, Double longitude, Double latitude) {
    	String lockName = "RefreshPositioning:" + userId;
    	long waitTime = RedisLockDefaultConstant.WAIT_TIME;
    	long leaseTime = RedisLockDefaultConstant.LEASE_TIME;
    	TimeUnit timeUnit = RedisLockDefaultConstant.TIMEUNIT;
    	LockType lockType = LockType.FAIR;
    	try {
    		boolean tryLock = redisLockClient.tryLock(lockName, lockType, waitTime, leaseTime, timeUnit);
    		if (tryLock) {
				Date now = DateUtils.now();
				Date expireTime = DateUtils.addDateDays(now, 1);
				UserLocationLog userLocation = getUserLocation(userId);
				if (Objects.isNull(userLocation)) {
					userLocation = new UserLocationLog();
					userLocation.setUserId(userId);
					userLocation.setCreateTime(now);
				}
				userLocation.setLatitude(latitude.toString());
				userLocation.setLongitude(longitude.toString());
				userLocation.setExpireTime(expireTime);
				userLocation.setUpdateTime(now);
				this.saveOrUpdate(userLocation);
    		}
    	} catch (InterruptedException e) {
    		throw Exceptions.unchecked(e);
    	} finally {
    		redisLockClient.unLock(lockName, lockType);
    	}
    }

    /**
     * 清除定位
     *
     * @param userId
     */
    @Override
    public void clearLocation(Long userId) {
        Date now = DateUtils.now();
        UserLocationLog userLocation = getUserLocation(userId);
        if (userLocation != null) {
            userLocation.setExpireTime(now);
            this.updateById(userLocation);
        }
    }


    /**
     * 获取用户定位信息，獲取附近商家
     *
     * @return
     */
    @Override
    public Result nearbyBusinesses(NearbyBusinessSearchDTO nearbyBusinessSearchDTO) {
        Double longitude = nearbyBusinessSearchDTO.getLongitude();
        Double latitude = nearbyBusinessSearchDTO.getLatitude();
        Integer pageNo = nearbyBusinessSearchDTO.getPageNo();
        Long userId = nearbyBusinessSearchDTO.getUserId();
        Boolean isAll = nearbyBusinessSearchDTO.getIsAll();
        if (Func.isEmpty(longitude) || Func.isEmpty(latitude) || longitude == 0 || latitude == 0) {
            return Result.createFail(TipConstant.OPEN_LOCATION);
        }
        PgPage page = new PgPage();
        page.setPageNo(pageNo);
        page.setPageSize(10);
        page.setList(Lists.newArrayList());
        // 刷新定位
        userCacheManager.updateGeo(userId, longitude, latitude);
        refreshPositioning(userId, longitude, latitude);
        if (!isAll) {
			List<Long> memberIds = businessCacheManager.getBusinessGeoMember(longitude, latitude);
			if (memberIds.size() == 0) {
                return Result.createSuccessData(page);
            }
            return Result.createSuccessData(PgPage.of(businessService.findNearbyBusinesses(nearbyBusinessSearchDTO, memberIds)));
        }
        return Result.createSuccessData(PgPage.of(businessService.findNearbyBusinesses(nearbyBusinessSearchDTO, Lists.newArrayList())));
    }
}
