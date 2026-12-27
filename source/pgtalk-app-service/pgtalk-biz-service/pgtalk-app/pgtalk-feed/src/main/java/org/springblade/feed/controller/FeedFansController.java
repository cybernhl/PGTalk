package org.springblade.feed.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.feed.model.dto.SubscribeUserDTO;
import org.springblade.feed.service.FeedFansService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.feed.vo.FeedSubscribe;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;


/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-03-09
 */
@RestController
@RequestMapping("/feedFans")
@Api(tags = "朋友圈追踪管理")
public class FeedFansController {

	@Autowired
	private FeedFansService feedFansService;

	@ApiOperation("追踪朋友圈")
	@Login
	@GetMapping("/subscribe/{userId}")
	public Result subscribe(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long userId) {
		Boolean success = feedFansService.subscribe(userId, loginUserId, 1);
		if (success != null && success) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@ApiOperation("一键追踪")
	@Login
	@PostMapping("/subscribeUsers")
	public Result subscribeUsers(@ApiIgnore @LoginUser Long loginUserId, @RequestBody SubscribeUserDTO subscribeUserDTO) {
		boolean success = feedFansService.subscribeUsers(subscribeUserDTO.getIds(), loginUserId);
		if (success) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@ApiOperation("取消朋友圈追踪")
	@Login
	@GetMapping("/unSubscribe/{userId}")
	public Result unSubscribe(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long userId) {
		boolean success = feedFansService.unSubscribe(userId, loginUserId);
		if (success) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@ApiOperation("获取追踪列表")
	@Login
	@GetMapping("/getFeedSubscribeList")
	public Result<List<FeedSubscribe>> getFeedSubscribeList(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
		List<FeedSubscribe> list = feedFansService.getFeedSubscribeList(pageDTO, loginUserId);
		return Result.createSuccessData(list);
	}

	@ApiOperation("获取好友粉丝列表")
	@Login
	@GetMapping("/getFriendFeedSubscribeList")
	public Result getFriendFeedSubscribeList(@ApiIgnore @LoginUser Long loginUserId, Long friendId, PageDTO pageDTO) {
		return Result.data(feedFansService.getFriendFeedSubscribeList(pageDTO, loginUserId, friendId));
	}

	@ApiOperation("是否開啓推送通知")
	@Login
	@GetMapping("/enablePush")
	public Result enablePush(@ApiIgnore @LoginUser Long loginUserId,  @RequestParam Long userId , @RequestParam Integer isSubscribe) {
		return Result.createSuccessData(feedFansService.enablePush(userId, loginUserId, isSubscribe));
	}
}
