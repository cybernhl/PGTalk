package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.dto.LiveUserDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.service.LiveUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * <p>
 * 主播 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
@Api(tags = "主播")
@RestController
@RequestMapping("/liveUser")

public class LiveUserController {

	@Autowired
	private LiveUserService liveUserService;

	@ApiOperation("申请开通直播")
	@Login
	@PostMapping("applyLive")
	public Result applyLive(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LiveUserDTO liveUserDTO) {
		boolean success = liveUserService.saveLiveUser(loginUserId, liveUserDTO);
		if (success) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@ApiOperation("获取主播审核状态")
	@Login
	@PostMapping("getAuditStatus")
	public Result getAuditStatus(@ApiIgnore @LoginUser Long loginUserId) {
		return liveUserService.getAuditStatus(loginUserId);
	}

	@ApiOperation("获取主播房间状态状态")
	@Login
	@PostMapping("getLiveUserStatus")
	public Result<Integer> getLiveUserStatus(@ApiIgnore @LoginUser Long loginUserId) {
		int status = liveUserService.getLiveUserStatus(loginUserId);
		return Result.createSuccessData(status);
	}
}
