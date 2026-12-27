package org.springblade.user.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jodd.util.ArraysUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.CommonUtil;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.UserLocationLog;
import org.springblade.system.cache.ParamCache;
import org.springblade.user.cache.BusinessCacheManager;
import org.springblade.user.cache.UserCacheManager;
import org.springblade.im.user.vo.AppRegionVO;
import org.springblade.user.model.vo.BusinessCategoryInfoVO;
import org.springblade.user.model.vo.RegionVO;
import org.springblade.user.service.BusinessCategoryService;
import org.springblade.user.service.BusinessService;
import org.springblade.user.service.UserLocationLogService;
import org.springblade.user.service.UserLoginLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Api(tags = "通用")
@Slf4j
@Controller
@RequestMapping("/common")
public class CommonController {

	@Autowired
	private BusinessService businessService;

	@Autowired
	private UserCacheManager userCacheManager;

	@Autowired
	private BusinessCacheManager businessCacheManager;

	@Autowired
	private BladeStringRedis bladeRedis;

	@Autowired
	private UserLocationLogService userLocationLogService;

	@Autowired
	private UserLoginLogService userLoginLogService;

	@Autowired
	private BusinessCategoryService businessCategoryService;

	/**
	 * 查询国码是否支持语音播报
	 *
	 * @return
	 */
	@ApiOperation("查询国码是否支持语音播报")
	@ResponseBody
	@RequestMapping(value = "/getVoice", method = {RequestMethod.GET, RequestMethod.POST})
	public Result getVoice(String country) {
		boolean isEnableOpenVoiceMessage = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启语音短信功能.getCode()), true);
		if(!isEnableOpenVoiceMessage){
			return Result.createSuccessData(false);
		}
		//去掉加号
		String nationalCode = StringUtils.defaultString(country, "86");
		if (nationalCode.contains("+")) {
			nationalCode = nationalCode.substring(1);
		}
		String voiceCountry = StringUtils.defaultString(ParamCache.getValue(SysConfigEnum.台灣善意短信平台语音支持國家國碼.getCode()), "886、852、65、60、62、66、81、82、1、61");
		String[] countryArrays = Func.split(voiceCountry, "、");
		boolean voiceFlag = ArraysUtil.contains(countryArrays, nationalCode);
		return Result.createSuccessData(voiceFlag);
	}

	@ResponseBody
	@GetMapping("/initBusiness")
	public Result initBusiness() {
		businessCacheManager.deleteBusinessGeo();
		List<Business> list = businessService.getBusinessList(IsEnable.enabled.getCode());
		for (Business business : list) {
			if (CommonUtil.checkGPS(business.getLongitude(), business.getLatitude())) {
				businessCacheManager.addBusinessGeo(business.getUserId(), Double.parseDouble(business.getLongitude()), Double.parseDouble(business.getLatitude()));
			}
		}
		return Result.createSimpleSuccess("初始化成功");
	}

	@ResponseBody
	@GetMapping("/initPeopleNearby")
	public Result initPeopleNearby() {
		bladeRedis.del("user_geo");
		List<UserLocationLog> list = userLocationLogService.list(Wrappers.<UserLocationLog>lambdaQuery().ge(UserLocationLog::getCreateTime, DateUtils.now()));
		for (UserLocationLog userLocationLog : list) {
			if (CommonUtil.checkGPS(userLocationLog.getLongitude(), userLocationLog.getLatitude())) {
				userCacheManager.addUserGeo(userLocationLog.getUserId(), Double.parseDouble(userLocationLog.getLongitude()), Double.parseDouble(userLocationLog.getLatitude()));
			}
		}
		return Result.createSimpleSuccess("初始化成功");
	}

	@ApiOperation("地区")
	@ResponseBody
	@GetMapping("/region")
	public Result<List<RegionVO>> region() {
		return businessService.region();
	}

	@ApiOperation("APP地区")
	@ResponseBody
	@GetMapping("/appRegion")
	public Result<List<AppRegionVO>> appRegion() {
		return businessService.appRegion();
	}


	@ApiOperation("商家类型")
	@ResponseBody
	@GetMapping("/businessType")
	public Result getBusinessType() {
		return businessService.getBusinessType();
	}

	@ApiOperation("商家分類")
	@ResponseBody
	@GetMapping("/businessCategory")
	public Result<List<BusinessCategoryInfoVO>> businessCategory() {
		return Result.data(businessCategoryService.getBusinessCategoryList());
	}


	@Login
	@ApiOperation("获取配置")
	@ResponseBody
	@GetMapping("/config")
	public Result<String> getConfig(String key) {
		return Result.createSuccessData(ParamCache.getValue(key));
	}

	@ResponseBody
	@GetMapping("/cleanCache")
	public Result cleanCache(String key) {

		if (!StringUtils.startsWith(key, RedisConstant.LIVE_RTC_TOKEN) && !StringUtils.startsWith(key, RedisConstant.LIVE_RTM_TOKEN)) {
			return Result.createFail("fail");
		}
		Set<String> set = bladeRedis.keys(key);
		Long del = bladeRedis.del(set);
		return Result.createSuccessData(del);
	}

	@ApiOperation("最后一次登录信息")
	@ResponseBody
	@GetMapping("/getLastLoginInfo")
	public Result getLastLoginInfo(@RequestParam Long userId) {
		return userLoginLogService.getLastLoginInfo(userId);
	}
}
