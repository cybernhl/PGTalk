package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.dto.LiveUserInfo;
import org.springblade.im.live.dto.LivingRoomDTO;
import org.springblade.im.live.enums.RoomType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.*;
import org.springblade.live.model.vo.EnterLiveRoomVo;
import org.springblade.live.model.vo.LiveRoomInfo;
import org.springblade.live.model.vo.LiveViewerVO;
import org.springblade.live.model.vo.StartLiveInfoVO;
import org.springblade.live.service.LiveConsumptionRecordService;
import org.springblade.live.service.LiveRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
@Api(tags = "直播室")
@RestController
@RequestMapping("/liveRoom")

public class LiveRoomController {

    @Autowired
    private LiveRoomService liveRoomService;
    @Autowired
	private LiveConsumptionRecordService liveConsumptionRecordService;

    @ApiOperation("获取直播间")
    @Login
    @PostMapping("getLiveRoomList")
    public Result<List<Map<String, Object>>> getLiveRoomList(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LivingRoomDTO livingRoomDTO) {
        List<Map<String, Object>> list = liveRoomService.getLiveRoomList(loginUserId,livingRoomDTO);
        return Result.createSuccessData(list);
    }

	@ApiOperation("获取開播直播间")
	@Login
	@PostMapping("getOpenLiveRoomList")
	public Result<List<Map<String, Object>>> getOpenLiveRoomList(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LivingRoomDTO livingRoomDTO) {
		List<Map<String, Object>> list = liveRoomService.getOpenLiveRoomList(loginUserId,livingRoomDTO);
		return Result.createSuccessData(list);
	}

    @Login
    @ApiOperation("获取正在开播数量")
    @PostMapping("getInProgressNum")
    public Result<Integer> getInProgressNum(@ApiIgnore @LoginUser Long loginUserId) {
        return Result.createSuccessData(liveRoomService.getInProgressNum(loginUserId));
    }

    @ApiOperation("获取关注的主播列表")
    @Login
    @GetMapping("getSubscribeRoomList")
    public Result<List<Map<String, Object>>> getSubscribeRoomList(@ApiIgnore @LoginUser Long loginUserId, SubscribeLiveDTO subscribeDTO) {
        List<Map<String, Object>> list = liveRoomService.getSubscribeRoomList(subscribeDTO, loginUserId);
        return Result.createSuccessData(list);
    }

    @ApiOperation("获取推荐主播")
    @Login
    @GetMapping("getRecommendRoomList")
    public Result<List<Map<String, Object>>> getRecommendRoomList(@ApiIgnore @LoginUser Long loginUserId) {
        List<Map<String, Object>> list = liveRoomService.getRecommendRoomList(loginUserId);
        return Result.createSuccessData(list);
    }

    @ApiOperation("主播开播")
    @Login
    @PostMapping("startLiveRoom")
    public Result<StartLiveInfoVO> openRoom(@ApiIgnore @LoginUser Long loginUserId, @RequestBody StartLiveRoomDTO startLiveRoomDTO) {
        if (startLiveRoomDTO.getRoomType() == RoomType.pay.getType()) {
            if (startLiveRoomDTO.getPayMoney() == null || startLiveRoomDTO.getPayMoney().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.createFail(TipConstant.ERROR);
            }
        }
		if (startLiveRoomDTO.getRoomType() == RoomType.password.getType()) {
            if (StringUtils.isBlank(startLiveRoomDTO.getRoomPwd())) {
                return Result.createFail(TipConstant.ERROR);
            }
        }
		if (startLiveRoomDTO.getRoomType() == RoomType.buy.getType()) {
            if (StringUtils.isBlank(startLiveRoomDTO.getBuyUrl())) {
                return Result.createFail(TipConstant.ERROR);
            }
            if (StringUtils.isBlank(startLiveRoomDTO.getGoodImg())) {
                return Result.createFail(TipConstant.ERROR);
            }
        }
		if (startLiveRoomDTO.getRoomType() == RoomType.ticket.getType()) {
			if (Func.isEmpty(startLiveRoomDTO.getConcertId())) {
				return Result.createFail(TipConstant.PLEASE_ENTER_ACTIVITY_ID);
			}
		}
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        return liveRoomService.startLiveRoom(user, startLiveRoomDTO);
    }

    @ApiOperation("结束直播")
    @Login
    @PostMapping("stopLiveRoom")
	@RedisLock(value = "stopLiveRoom:", param = "#loginUserId")
	public Result stopLiveRoom(@ApiIgnore @LoginUser Long loginUserId) {
        Result responseData = liveRoomService.stopLiveRoom(loginUserId);
        return responseData;
    }

    @ApiOperation("进入房间")
    @Login
    @PostMapping("enterLiveRoom")
    public Result enterLiveRoom(@ApiIgnore @LoginUser Long loginUserId, @RequestBody EnterRoomDTO enterRoomDTO) {
        return liveRoomService.enterLiveRoom(loginUserId, enterRoomDTO);
    }

    @ApiOperation("离开房间")
    @Login
    @PostMapping("quitLiveRoom")
    public Result quitLiveRoom(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LiveRoomDTO liveRoomDTO) {
        return liveRoomService.quickLiveRoom(loginUserId, liveRoomDTO);
    }

    @ApiOperation("获取直播間觀眾")
    @Login
    @GetMapping("getOnlineViewer")
    public Result<List<LiveUserInfo>> getOnlineViewer(ViewerDTO viewerDTO) throws URISyntaxException, ExecutionException, InterruptedException {
        List<LiveUserInfo> list = liveRoomService.getOnlineViewer(viewerDTO);
        return Result.createSuccessData(list);
    }

	@ApiOperation("直播間前三")
	@Login
	@GetMapping("/liveTopThree/{liveId}")
	public Result<List<LiveUserInfo>> liveTopThree(@PathVariable Long liveId) {
		return Result.createSuccessData(liveRoomService.liveTopThreeLeaderboard(liveId));
	}

	@ApiOperation("直播間觀眾列表")
	@Login
	@GetMapping("getOnlineViewerList")
	public Result<LiveViewerVO> getOnlineViewerList(ViewerDTO viewerDTO) throws ExecutionException, InterruptedException {
		return Result.createSuccessData(liveRoomService.getOnlineViewerList(viewerDTO));
	}

	@ApiOperation("直播間所有觀眾列表")
	@Login
	@GetMapping("getAllOnlineViewerList")
	public Result<LiveViewerVO> getAllOnlineViewerList(ViewerDTO viewerDTO) throws ExecutionException, InterruptedException {
		return Result.createSuccessData(liveRoomService.getAllOnlineViewerList(viewerDTO));
	}

    @ApiOperation("获取成就值")
    @Login
    @GetMapping("getOnlineViewerCount")
    public Result<Long> getOnlineViewerCount(@ApiIgnore @LoginUser Long loginUserId, LiveRoomDTO liveRoomDTO) throws URISyntaxException {
        return liveRoomService.getOnlineViewerCount(liveRoomDTO,loginUserId);
    }

	@ApiOperation("获取礼物总金额")
	@Login
	@GetMapping("getLiveGiftMoney")
	public Result<BigDecimal> getLiveGiftMoney(@ApiIgnore @LoginUser Long loginUserId, @RequestParam("liveRecordId") Long liveRecordId, Integer currencyType) throws URISyntaxException {
    	if (currencyType == null) {
    		currencyType = 0;
		}
		BigDecimal money = liveConsumptionRecordService.statisticsSumGiftMoneyByRecordId(liveRecordId,currencyType);
		return Result.createSuccessData(money);
	}

    @ApiOperation("获取房间信息")
    @Login
    @GetMapping("getRoomInfo")
    public Result<EnterLiveRoomVo> getRoomInfo(@ApiIgnore @LoginUser Long loginUserId, EnterRoomDTO enterRoomDTO) {
        EnterLiveRoomVo enterLiveRoomVo = liveRoomService.getRoomInfo(enterRoomDTO.getLiveId(), loginUserId);
        return Result.createSuccessData(enterLiveRoomVo);
    }

    @ApiOperation("获取直播房间详情")
    @Login
    @GetMapping("getOneLiveRoom/{recordId}")
    public Result<LiveRoomInfo> getOneLiveRoom(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long recordId) {
        LiveRoomInfo liveRoomInfo = liveRoomService.getOneLiveRoom(recordId,loginUserId);
        return Result.createSuccessData(liveRoomInfo);
    }

	@ApiOperation("获取直播间状态")
	@Login
	@GetMapping("getLiveRoomStatus/{anchorId}")
	public Result<LiveRoomInfo> getLiveRoomStatus(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long anchorId) {
		LiveRoomInfo liveRoomInfo = liveRoomService.getLiveRoomStatus(loginUserId,anchorId);
		return Result.createSuccessData(liveRoomInfo);
	}

	@ApiOperation("更新房間信息")
	@PostMapping("updateRoomInfo")
	public Result<Boolean> updateRoomInfo(@ApiIgnore @LoginUser Long loginUserId, @RequestBody StartLiveRoomDTO startLiveRoomDTO) {
		return liveRoomService.updateRoomInfo(loginUserId, startLiveRoomDTO);
	}
}
