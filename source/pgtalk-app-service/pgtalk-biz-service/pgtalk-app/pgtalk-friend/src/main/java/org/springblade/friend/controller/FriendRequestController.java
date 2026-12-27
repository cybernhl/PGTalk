package org.springblade.friend.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.friend.service.FriendRequestService;
import org.springblade.im.friend.vo.FriendRequestVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

@Api(tags = "好友邀請")
@RestController
@RequestMapping("/friendRequest")
public class FriendRequestController {

	@Autowired
	private FriendRequestService friendRequestService;

	@GetMapping("list")
	@ApiOperation("好友邀請")
	public Result<PgPage<FriendRequestVO>> getFriendRequestList(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "1") Integer pageNo) {
		return Result.data(friendRequestService.getFriendRequest(loginUserId, pageNo));
	}

	@GetMapping("count")
	@ApiOperation("好友邀請數量")
	public Result<Integer> getFriendRequestCount(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.data(friendRequestService.getFriendRequestCount(loginUserId));
	}

	@GetMapping("/delAll")
	@ApiOperation("刪除所有好友邀請")
	public Result<Boolean> delAll(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.data(friendRequestService.deleteUserFriendRequest(loginUserId));
	}

	@GetMapping("/del/{friendId}")
	@ApiOperation("刪除好友邀請")
	public Result<Boolean> delFriendRequest(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long friendId) {
		return Result.data(friendRequestService.deleteFriendRequest(friendId, loginUserId));
	}
}
