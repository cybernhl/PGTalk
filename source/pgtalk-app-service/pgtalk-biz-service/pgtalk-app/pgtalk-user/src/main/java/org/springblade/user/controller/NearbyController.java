package org.springblade.user.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.user.cache.UserCacheManager;
import org.springblade.im.user.dto.NearbyBusinessSearchDTO;
import org.springblade.user.service.BusinessService;
import org.springblade.user.service.UserLocationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

@Api(tags = "附近相关")
@RequestMapping(value = "/geo", method = {RequestMethod.GET, RequestMethod.POST})
@Controller
public class NearbyController {

	@Autowired
	private BusinessService businessService;

	@Autowired
	private UserLocationLogService userLocationLogService;

	@Autowired
	private UserCacheManager userCacheManager;

	/**
	 * 更新客户端的位置信息
	 *
	 * @param loginUserId
	 * @param longitude 经度
	 * @param latitude  纬度
	 */
	@Login
	@RequestMapping("/updateGeo")
	@ResponseBody
	public Result updateGeo(@ApiIgnore @LoginUser Long loginUserId,
							double longitude, double latitude) {
		// 超出半径为5m的区域才更新坐标否则不更新
		List<GeoResult<RedisGeoCommands.GeoLocation<String>>> memList = userCacheManager.getUserGeo(longitude, latitude);
		boolean isOutSide = true;
		for (GeoResult<RedisGeoCommands.GeoLocation<String>> m : memList) {
			if (Long.parseLong(m.getContent().getName()) == loginUserId) {
				isOutSide = false;
			}
		}
		if (isOutSide) {
			userCacheManager.addUserGeo(loginUserId, longitude, latitude);
			userLocationLogService.refreshPositioning(loginUserId, longitude, latitude);
		}
		return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
	}

	/**
	 * 附近的人
	 *
	 * @param loginUserId
	 * @param longitude
	 * @param latitude
	 * @return
	 */
	@Login
	@ApiOperation("附近的人")
	@RequestMapping("/findNearby")
	@ResponseBody
	public Result findNearby(@ApiIgnore @LoginUser Long loginUserId,
							 double longitude, double latitude, @RequestParam(defaultValue = "1") int pageNo,
							 @RequestParam(defaultValue = "") String sex) {
		return userLocationLogService.peopleNearby(loginUserId, longitude, latitude, sex, pageNo);
	}

	@Login
	@ApiOperation("清除定位")
	@PostMapping("/clearLocation")
	@ResponseBody
	public Result clearLocation(@ApiIgnore @LoginUser Long loginUserId) {
		userLocationLogService.clearLocation(loginUserId);
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	/**
	 * 附近的商家
	 *
	 * @param loginUserId
	 * @return
	 */
	@Login
	@ApiOperation("附近的商家")
	@RequestMapping("/findNearbyBusiness")
	@ResponseBody
	public Result findNearbyBusiness(@ApiIgnore @LoginUser Long loginUserId, NearbyBusinessSearchDTO nearbyBusinessSearchDTO) {
		nearbyBusinessSearchDTO.setUserId(loginUserId);
		return userLocationLogService.nearbyBusinesses(nearbyBusinessSearchDTO);
	}
}
