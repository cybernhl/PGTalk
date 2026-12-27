package org.springblade.live.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.vo.LiveBlackVO;
import org.springblade.live.service.ILiveBlackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;


/**
 * 直播黑名單控制器
 */
@RestController
@RequestMapping("/liveChatBlack")
@Api(value = "", tags = "直播黑名單")
public class LiveBlackController {

	@Autowired
	private ILiveBlackService liveBlackService;

	/**
	 * 黑名单
	 */
	@Login
	@GetMapping("/getBlackList")
	@ApiOperation(value = "黑名单列表", notes = "传入voiceChatBlack")
	public Result<List<LiveBlackVO>> getBlackList(@ApiIgnore @LoginUser Long loginUserId) {
		List<LiveBlackVO> list = liveBlackService.getBlackList(loginUserId);
		return Result.createSuccessData(list);
	}

	/**
	 * 添加黑名单
	 */
	@Login
	@PostMapping("/submit")
	@ApiOperation(value = "设置黑名单", notes = "添加黑名单")
	public Result submit(@ApiIgnore @LoginUser Long loginUserId, @RequestParam  long anchorId ) {
		boolean success = liveBlackService.submit(loginUserId, anchorId);
		if (success) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 删除
	 */
	@Login
	@PostMapping("/remove")
	@ApiOperation(value = "删除", notes = "移除黑名单")
	public Result remove(@ApiIgnore @LoginUser Long loginUserId,  @RequestParam  long anchorId) {
		boolean success = liveBlackService.removeBlack(loginUserId, anchorId);
		if (success) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}
}
