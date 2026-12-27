package org.springblade.friend.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.friend.service.FriendService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;

/**
 * @author Tyd
 * @date 2021/06/08 9:11
 */
@RestController
@RequestMapping(value = "/user", method = {RequestMethod.GET, RequestMethod.POST})
@Api(tags = "好友管理")

public class UserController {

	@Autowired
	private FriendService friendService;

	/***
	 * 判断两人是否是星标好友
	 *
	 * @Title: isStarFriend
	 * @param loginUserId
	 * @param friendId
	 * @return
	 * @return ResponseData
	 * @author: LN
	 * @since: 2019年4月8日 上午10:41:51
	 */
	@ApiOperation("判断两人是否是星标好友")
	@ResponseBody
	@Login
	@RequestMapping(value = "/isStarFriend", method = RequestMethod.POST)
	public Result isStarFriend(@ApiIgnore @LoginUser Long loginUserId,
							   @RequestParam(value = "friendId", defaultValue = "0") Long friendId) {
		Integer flag = friendService.isStarFriend(loginUserId, friendId);
		if (flag > 0) {
			return Result.createSimpleSuccess(TipConstant.NOT_STAR_FRIEND);
		} else {
			return Result.createFail(TipConstant.NOT_STAR_FRIEND);
		}
	}

	/***
	 * 标记为星标好友
	 *
	 * @Title: setStarFriend
	 * @param userId
	 * @param friendId
	 * @return
	 * @throws IOException
	 * @return ResponseData
	 * @author: LN
	 * @since: 2019年4月8日 上午10:55:13
	 */
	@ApiOperation("标记为星标好友")
	@Login
	@RequestMapping("/setStarFriend")
	@ResponseBody
	public Result setStarFriend(@RequestParam(value = "userId", defaultValue = "0") Long userId,
								@RequestParam(value = "friendId", defaultValue = "0") Long friendId) {
		if (userId > 0 && friendId > 0) {
			int row = friendService.setStarFriend(userId, friendId);
			switch (row) {
				case -1:
					return Result.getResponse(2, "请先添加好友");
				case 1:
					return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
				default:
					return Result.createFail(TipConstant.ERROR);
			}
		}
		return Result.createFail(TipConstant.ERROR);
	}
}
