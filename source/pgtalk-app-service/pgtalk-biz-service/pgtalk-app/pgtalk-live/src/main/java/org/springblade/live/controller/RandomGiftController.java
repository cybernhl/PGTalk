package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.live.model.dto.GiftRewardDTO;
import org.springblade.live.model.vo.GiftLotteryVO;
import org.springblade.live.model.vo.RandomGiftListVO;
import org.springblade.live.service.ILiveRandomGiftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 隨機禮物
 *
 * @author Tyd
 * @date 2022-11-08 14:47
 */
@Api(tags = "隨機禮物")
@RestController
@RequestMapping("/randomGift")
public class RandomGiftController {

	@Autowired
	private ILiveRandomGiftService liveRandomGiftService;

	@ApiOperation("隨機禮物")
	@GetMapping("/list")
	public Result<PgPage<RandomGiftListVO>> randomGift(PageDTO page) {
		return Result.data(liveRandomGiftService.getLiveRandomGiftList(page));
	}

	@ApiOperation("購買")
	@PostMapping("/pay")
	public Result<GiftLotteryVO> pay(@ApiIgnore @LoginUser Long loginUserId, @RequestBody GiftRewardDTO giftReward) {
		return liveRandomGiftService.lottery(loginUserId, giftReward);
	}
}
