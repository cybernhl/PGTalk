package org.springblade.live.controller;

import com.alibaba.fastjson.JSON;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Base64Util;
import org.springblade.im.live.dto.LeaderboardSearchDTO;
import org.springblade.im.live.enums.LiveCurrencyType;
import org.springblade.live.config.live.LiveShareConfig;
import org.springblade.live.model.dto.GiftRewardDTO;
import org.springblade.live.model.dto.UserInfoDTO;
import org.springblade.live.model.vo.SpecialEfficacyVO;
import org.springblade.live.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 直播
 *
 * @author Tyd
 * @date 2021-01-16 16:33
 */
@Api(tags = "直播")
@Controller
@Slf4j
@RequestMapping("/live")
public class LiveController {

	@Autowired
	private LiveClassifyService liveClassifyService;

	@Autowired
	private LiveGiftService liveGiftService;

	@Autowired
	private LiveConsumptionRecordService liveConsumptionRecordService;

	@Autowired
	private LiveMuteService liveMuteService;

	@Autowired
	private LiveCaveatService liveCaveatService;

	@Autowired
	private AgoraService agoraService;

	@Autowired
	private LiveShareConfig liveShareConfig;

	@Autowired
	private LiveRoomRecordService liveRoomRecordService;

	@Autowired
	private ILiveSpecialEfficacyService liveSpecialEfficacyService;

	@Autowired
	private ILiveRoomAdminService liveRoomAdminService;

	@Login
	@ApiOperation("直播分类")
	@GetMapping("/classify")
	@ResponseBody
	public Result classify() {
		return liveClassifyService.liveClassify();
	}

	@Login
	@ApiOperation("礼物列表")
	@GetMapping("/giftList")
	@ResponseBody
	public Result giftList(@RequestParam(value = "currencyType", required = false, defaultValue = "0") @ApiParam(value = "货币类型 0 PGP 1 钻石") Integer currencyType) {
		return liveGiftService.giftList(currencyType);
	}

	@Login
	@ApiOperation("打赏")
	@PostMapping("/reward")
	@ResponseBody
	@RedisLock(value = "LiveRewardLock:", param = "#giftReward.userId")
	public Result reward(@ApiIgnore @LoginUser Long loginUserId, @RequestBody GiftRewardDTO giftReward) {
		giftReward.setUserId(loginUserId);
		if (giftReward.getCurrencyType() == null) {
			giftReward.setCurrencyType(LiveCurrencyType.PGP.getCode());
		}
		return liveConsumptionRecordService.reward(giftReward);
	}

	@Login
	@ApiOperation("用户信息")
	@GetMapping("/getUserInfo")
	@ResponseBody
	public Result getUserInfo(UserInfoDTO userInfoDTO) {
		boolean isMute = liveMuteService.isMute(userInfoDTO.getUserId(), userInfoDTO.getLiveId());
		boolean liveAdmin = liveRoomAdminService.isLiveAdmin(userInfoDTO.getUserId(), userInfoDTO.getLiveId());
		Map<String, Object> data = new HashMap<>();
		data.put("isMute", isMute);
		data.put("isLiveAdmin", liveAdmin);
		return Result.createSuccessData(data);
	}

	@Login
	@ApiOperation("直播警告")
	@GetMapping("/caveat")
	@ResponseBody
	public Result caveat(@RequestParam(defaultValue = "zh-tc") String language) {
		return Result.createSuccessData(liveCaveatService.getLiveCaveat(language));
	}

	@ApiOperation("鉴黄回调地址")
	@ResponseBody
	@PostMapping("/identifyYellow/callback")
	public Result identifyYellowCallback(@RequestBody Map<String, Object> params) {
		return agoraService.identifyYellowCallback(JSON.toJSONString(params));
	}

	@ApiOperation("实时消息回调地址")
	@ResponseBody
	@PostMapping("/realTimeMessage/callback")
	public Result realTimeMessageCallback(HttpServletRequest request, @RequestBody Map<String, Object> params) {
		String signature = request.getHeader("Agora-Signature");
		return agoraService.realTimeMessageCallback(JSON.toJSONString(params), signature);
	}

	@ApiOperation("直播投屏回调地址")
	@ResponseBody
	@PostMapping("/liveScreencast/callback")
	public Result liveScreencastMessageCallback(HttpServletRequest request, @RequestBody Map<String, Object> params) {
		String signature = request.getHeader("Agora-Signature");
		return agoraService.liveScreencastMessageCallback(JSON.toJSONString(params), signature);
	}

	@Login
	@ApiOperation("排行榜")
	@PostMapping("/leaderboard")
	@ResponseBody
	public Result leaderboard(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LeaderboardSearchDTO dto) {
		dto.setUserId(loginUserId);
		if (dto.getCurrencyType() == null) {
			dto.setCurrencyType(LiveCurrencyType.PGP.getCode());
		}
		return Result.data(liveConsumptionRecordService.liveLeaderboard(dto, false));
	}

	@Login
	@ApiOperation("生成直播分享地址")
	@PostMapping("/generateLiveShareAddress")
	@ResponseBody
	public Result generateLiveShareAddress(@RequestBody Map<String, String> params) {
		return liveRoomRecordService.generateLiveShareAddress(params);
	}

	@ApiOperation(value = "直播分享页", notes = "data为URLEnCode(Base64({\"description\":\"test\",\"avatar\":\"http://fubishi.oss-accelerate.aliyuncs.com/pgtalk/upload/20200508/1588943844020_01bd25a355db297d9e149ec659190a42.jpg\",\"title\":\"測試\"}))")
	@GetMapping("/liveSharing/{data}")
	public ModelAndView liveSharing(@PathVariable String data, ModelMap modelMap) {
		String decode;
		try {
			decode = Base64Util.decodeUrlSafe(data);
		} catch (Exception e) {
			log.error("直播分享页解析数据错误:{}, 編碼：{}", e.getMessage(), data, e);
			return new ModelAndView(new RedirectView(liveShareConfig.getDefaultLiveSharePage()));
		}
		Map<String, Object> map = JSON.parseObject(decode, Map.class);
		modelMap.addAllAttributes(map);
		return new ModelAndView("pgLiveStreamShare", modelMap);
	}

	@ApiOperation("直播特效")
	@GetMapping("/getLiveSpecialEfficacy")
	@ResponseBody
	@ApiImplicitParams({
		@ApiImplicitParam(name = "type", value = "特效類型 0 換臉 1 換背景", paramType = "path", dataType = "integer"),
	})
	public Result<List<SpecialEfficacyVO>> getLiveSpecialEfficacy(@RequestParam(defaultValue = "0") Integer type) {
		return Result.data(liveSpecialEfficacyService.getLiveSpecialEfficacy(type));
	}
}
