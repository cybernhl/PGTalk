package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.live.service.ILiveRoomAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 直播小幫手
 *
 * @author Tyd
 * @date 2021/12/20 14:05
 */
@Api(tags = "直播小幫手")
@RestController
@RequestMapping("/liveAdmin")
public class LiveAdminController {

	@Autowired
	private ILiveRoomAdminService liveRoomAdminService;

	@ApiOperation("添加直播小幫手")
	@PostMapping("/save/{audienceId}")
	public Result saveLiveAdmin(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long audienceId) {
		return liveRoomAdminService.saveLiveAdmin(audienceId, loginUserId);
	}

	@ApiOperation("移除直播小幫手")
	@PostMapping("/remove/{audienceId}")
	public Result deleteLiveAdmin(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long audienceId) {
		return liveRoomAdminService.deleteLiveAdmin(audienceId, loginUserId);
	}
}
