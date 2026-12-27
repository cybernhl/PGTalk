package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.live.vo.LiveCustomizeContentVO;
import org.springblade.live.model.vo.LiveLinkVO;
import org.springblade.live.service.ILiveIndexLinkService;
import org.springblade.live.service.ILiveModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 首頁
 *
 * @author Tyd
 * @date 2021/12/20 14:05
 */
@Api(tags = "首頁")
@RestController
@RequestMapping("/index")
public class IndexController {

	@Autowired
	private ILiveIndexLinkService liveIndexLinkService;

	@Autowired
	private ILiveModelService liveModelService;

	@ApiOperation("直播首頁LinK")
	@GetMapping("/getLiveIndexLink")
	public Result<LiveLinkVO> getLiveIndexLink() {
		return Result.data(liveIndexLinkService.getLiveIndexLink());
	}

	@ApiOperation("直播模塊")
	@GetMapping("/getLiveModel")
	public Result<List<LiveCustomizeContentVO>> getLiveModel(@ApiIgnore @LoginUser Long loginUserId, @ApiParam("模塊類型 2 正在熱播 3 熱門直播主") @RequestParam Integer modelType, @ApiParam("分類ID") @RequestParam(defaultValue = "0") Long liveClassifyId) {
		return Result.data(liveModelService.getLiveModel(loginUserId, modelType, liveClassifyId));
	}

}
