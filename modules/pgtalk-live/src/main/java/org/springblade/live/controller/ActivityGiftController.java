package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.live.vo.LiveActivityGiftUserVO;
import org.springblade.live.model.dto.GiftRewardDTO;
import org.springblade.live.model.vo.*;
import org.springblade.live.service.ILiveActivityAdvertService;
import org.springblade.live.service.ILiveActivityCategoryService;
import org.springblade.live.service.ILiveActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 榜單活動禮
 *
 * @author Tyd
 * @date 2022-12-19 15:06
 */
@Api(tags = "榜單活動禮")
@RestController
@RequestMapping("/activityGift")
public class ActivityGiftController {

    @Autowired
    private ILiveActivityCategoryService liveActivityCategoryService;
    @Autowired
    private ILiveActivityAdvertService liveActivityAdvertService;
    @Autowired
    private ILiveActivityService liveActivityService;

    @ApiOperation("活動禮廣告分類")
    @GetMapping("/category")
    public Result<List<LiveActivityCategoryInfoVO>> getLiveActivityCategoryList() {
        return Result.data(liveActivityCategoryService.getLiveActivityCategoryList());
    }

    @ApiOperation("活動禮廣告")
    @GetMapping("/advert")
    public Result<PgPage<LiveActivityAdvertInfoVO>> getLiveActivityAdvert(@RequestParam(defaultValue = "0") Long activityType, PageDTO page) {
        return Result.data(liveActivityAdvertService.getLiveActivityAdvert(activityType, page));
    }

    @ApiOperation("活動禮廣告詳情")
    @GetMapping("/detail")
    public Result<LiveActivityDetailVO> getLiveActivityPageDetail(@RequestParam Long activityId) {
        return Result.data(liveActivityService.getLiveActivityPageDetail(activityId));
    }

    @ApiOperation("活動禮懸浮圖")
    @GetMapping("/float")
    public Result<List<LiveActivityFloatInfoVO>> getLiveActivityFloatList() {
        return Result.data(liveActivityService.getLiveActivityFloatList());
    }

    @ApiOperation("活動禮")
    @GetMapping("/list")
    public Result<List<LiveActivityInfoVO>> getLiveActivityList() {
        return Result.data(liveActivityService.getLiveActivityList());
    }

    @ApiOperation("活動禮榜單")
    @GetMapping("/leaderboard")
    public Result<PgPage<LiveActivityGiftUserVO>> getLiveActivityList(@RequestParam Long activityId, PageDTO page) {
        return Result.data(liveActivityService.getActivityGiftLeaderboard(activityId, page));
    }

    @ApiOperation("購買")
    @PostMapping("/pay")
    public Result<GiftLotteryVO> pay(@ApiIgnore @LoginUser Long loginUserId, @RequestBody GiftRewardDTO giftReward) {
        return liveActivityService.buyGift(loginUserId, giftReward);
    }
}
