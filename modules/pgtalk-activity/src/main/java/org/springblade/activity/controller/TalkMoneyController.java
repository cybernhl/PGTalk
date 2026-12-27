package org.springblade.activity.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.activity.model.dto.ChatAwardDTO;
import org.springblade.activity.model.vo.TalkMoneyVO;
import org.springblade.activity.service.IRecommendGoodsService;
import org.springblade.activity.service.ITalkMoneyActivityService;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.im.activity.entity.RecommendGoods;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * TalkMoney活动
 *
 * @author Tyd
 * @date 2021/01/28 16:53
 */
@Api(tags = "TalkMoney活动")
@Controller
@RequestMapping("/talkMoney")

public class TalkMoneyController {

	@Autowired
	private ITalkMoneyActivityService talkMoneyActivityService;

	@Autowired
	private IRecommendGoodsService recommendGoodsService;

    @Login
    @ApiOperation("初始化")
    @PostMapping("/main")
    @ResponseBody
    public Result<TalkMoneyVO> main(@ApiIgnore @LoginUser Long loginUserId) {
        return talkMoneyActivityService.getMain(loginUserId);
    }

	@Login
	@ApiOperation("活动弹窗")
	@PostMapping("/activityPopUps")
	@ResponseBody
	public Result activityPopUps(@ApiIgnore @LoginUser Long loginUserId) {
		return talkMoneyActivityService.activityPopUps(loginUserId);
	}

	@Login
	@ApiOperation("推荐商品")
	@PostMapping("/recommendGoods")
	@ResponseBody
	public Result<List<RecommendGoods>> recommendGoods() {
		return Result.createSuccessData(recommendGoodsService.getRecommendGoodsList());
	}

	@Login
	@ApiOperation("聊天奖励")
	@PostMapping("/chatAward")
	@ResponseBody
	@RedisLock(value = "TalkMoneyActivityChatAwardLock:", param = "#loginUserId")
	public Result chatAward(@ApiIgnore @LoginUser Long loginUserId, @RequestBody ChatAwardDTO chatAwardDTO) {
		return talkMoneyActivityService.chatAward(loginUserId, chatAwardDTO);
	}

	@ApiOperation("活动开关")
	@ResponseBody
	@GetMapping("/activityConfig")
	public Result activityConfig() {
		return talkMoneyActivityService.activityConfig();
	}
}
