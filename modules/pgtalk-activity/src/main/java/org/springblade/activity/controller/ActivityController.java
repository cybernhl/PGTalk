package org.springblade.activity.controller;

import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.activity.model.dto.BuyLotteryCountDTO;
import org.springblade.activity.model.dto.UserPrizeExchangeDTO;
import org.springblade.activity.service.ActivityPrizeExchangeService;
import org.springblade.activity.service.ActivityService;
import org.springblade.activity.service.UserActivityPrizeService;
import org.springblade.activity.service.UserPrizeExchangeRecordService;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.Activity;
import org.springblade.im.activity.entity.UserActivityPrize;
import org.springblade.im.activity.vo.ActivityPrizeExchangeVO;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 活动
 *
 * @author Tyd
 * @date 2020/4/10 10:46
 */
@Api(tags = "活动")
@Controller
@RequestMapping(value = "/activity",method = {RequestMethod.GET,RequestMethod.POST})
@CrossOrigin(origins ="*")
public class ActivityController {

	@Autowired
	private ActivityService imActivityService;

	@Autowired
	private UserActivityPrizeService userActivityPrizeService;

	@Autowired
	private ActivityPrizeExchangeService imActivityPrizeExchangeService;

	@Autowired
	private UserPrizeExchangeRecordService userPrizeExchangeRecordService;

	@RequestMapping("/index")
	public String index(String token, ModelMap modelMap) {
		modelMap.put("token", token);
		return "lotteryPage";
	}

	@RequestMapping("/detail")
	public String detail(Long activityId, ModelMap modelMap) {
		Activity activity = imActivityService.getById(activityId);
		if (Func.isEmpty(activity) || YesNoEnum.否.getCode().equals(activity.getIsShowDetail())) {
			return "redirect:" + ParamCache.getValue(SysConfigEnum.官網.getCode());
		}
		modelMap.put("content", activity.getDetail());
		modelMap.put("title", activity.getTitle());
		return "activityDetail";
	}

	@Login
	@ApiOperation("活动是否开启")
	@RequestMapping("/startActivity")
	@ResponseBody
	public Result startActivity(@ApiIgnore @LoginUser Long loginUserId) {
		return imActivityService.startActivity(loginUserId);
	}

	@Login
	@ApiOperation("初始化")
	@RequestMapping("/main")
	@ResponseBody
	public Result getMain(@ApiIgnore @LoginUser Long loginUserId) {
		return imActivityService.getMain(loginUserId);
	}

	@Login
	@ApiOperation("抽奖")
	@RequestMapping("/lottery")
	@ResponseBody
	@RedisLock(value = "LotteryLock:", param = "#loginUserId")
	public Result lottery(@ApiIgnore @LoginUser Long loginUserId) {
		return imActivityService.lottery(loginUserId);
	}

	@Login
	@ApiOperation("獎品列表")
	@RequestMapping("/prizeList")
	@ResponseBody
	public Result<PgPage<ActivityPrizeExchangeVO>> prizeList(Integer pageNo) {
		return imActivityPrizeExchangeService.prizeList(pageNo);
	}

	@Login
	@ApiOperation("兌獎")
	@PostMapping("/exchange")
	@ResponseBody
	@RedisLock(value = "ExchangeLock:", param = "#loginUserId")
	public Result exchange(@ApiIgnore @LoginUser Long loginUserId, @RequestBody UserPrizeExchangeDTO userPrizeExchangeRecord) {
		userPrizeExchangeRecord.setUserId(loginUserId);
		return userPrizeExchangeRecordService.exchange(userPrizeExchangeRecord);
	}

	@Login
	@ApiOperation("兌換列表")
	@RequestMapping("/exchangeRecordList")
	@ResponseBody
	public Result<PgPage<Map<String,Object>>> exchangeRecordList(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Integer status, @RequestParam(defaultValue = "1") Integer pageNo) {
		return userPrizeExchangeRecordService.getExchangeRecord(loginUserId, status, pageNo);
	}

	@Login
	@ApiOperation("用戶獎品列表")
	@RequestMapping("/userPrizeList")
	@ResponseBody
	public Result userPrizeList(@ApiIgnore @LoginUser Long loginUserId) {
		List<UserActivityPrize> list = userActivityPrizeService.getUserPrizeByUserId(loginUserId);
		HashMap<Object, Object> map = Maps.newHashMap();
		map.put("list", list);
		return Result.createSuccessData(map);
	}

	@Login
	@ApiOperation("购买抽奖次数")
	@PostMapping("/buyLotteryCount")
	@ResponseBody
	@RedisLock(value = "BuyLotteryCountLock:", param = "#loginUserId")
	public Result buyLotteryCount(@ApiIgnore @LoginUser Long loginUserId, @RequestBody BuyLotteryCountDTO dto) {
		dto.setUserId(loginUserId);
		return imActivityService.buyLotteryCount(dto);
	}

	@Login
	@ApiOperation("新活動頁面")
	@GetMapping("/activityPage")
	@ResponseBody
	public Result activityPage(@ApiIgnore @LoginUser Long loginUserId) {
		return imActivityService.activityPage(loginUserId);
	}
}
