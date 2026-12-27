package org.springblade.feed.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import oracle.jdbc.proxy.annotation.Post;
import org.apache.ibatis.annotations.Param;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.MongoPage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.DesUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.feed.config.LifeConfig;
import org.springblade.feed.model.dto.LifeBlackDTO;
import org.springblade.feed.model.dto.LifeSearchDTO;
import org.springblade.feed.service.FeedService;
import org.springblade.feed.service.IFeedBlackService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.feed.dto.FeedUpdateDTO;
import org.springblade.im.feed.entity.Feed;
import org.springblade.mongo.model.document.FeedDocVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.sql.SQLOutput;
import java.util.Map;

/**
 * Life动态
 *
 * @author Tyd
 * @date 2021/04/15 12:02
 */
@Api(tags = "Life动态")
@RestController
@RequestMapping(value = "/feed")
public class LifeController {

    @Autowired
    private FeedService feedService;

	@Autowired
	private IFeedBlackService feedBlackService;

	@Autowired
	private LifeConfig lifeConfig;

    @Login
    @ApiOperation("照片墙")
    @RequestMapping(value = "/photoWall", method = {RequestMethod.POST, RequestMethod.GET})
    public Result<MongoPage<FeedDocVo>> photoWall(@RequestParam(defaultValue = "1") int pageNo,
												  @ApiIgnore @LoginUser Long loginUserId,
												  @RequestParam(defaultValue = "0") Long feedId,
												  @RequestParam(required = false) String version,
												  @RequestParam(defaultValue = "0") Integer lifeSort) {
        return Result.createSuccessData(feedService.photoWall(pageNo, loginUserId, feedId, version,lifeSort));
    }

	@Login
	@ApiOperation("Life随机动态")
	@GetMapping("/lifeFeedRandom")
	public Result<MongoPage<FeedDocVo>> lifeFeedRandom(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "1") int pageNo,@RequestParam(defaultValue = "0") Integer lifeSort){
		return Result.createSuccessData(feedService.lifeFeedRandom(loginUserId, pageNo,lifeSort));
	}

    @Login
    @ApiOperation("life动态搜索")
    @PostMapping("/lifeFeedSearch")
    public Result<MongoPage<FeedDocVo>> lifeFeedSearch(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LifeSearchDTO dto) {
        return Result.createSuccessData(feedService.lifeFeedSearch(loginUserId, dto));
    }

    @Login
    @GetMapping("/getFeedCollect")
    @ApiOperation("朋友圈汇总数据")
    public Result<Map<String,Object>> getFeedCollect(@ApiIgnore @LoginUser Long loginUserId, @Param("userId") Long userId) {
        return Result.createSuccessData(feedService.getFeedCollect(userId,loginUserId));
    }

	@Login
	@ApiOperation("修改life貼文")
	@PostMapping(value = "/updateLife")
	public Result<Feed> updateFeed(@ApiIgnore @LoginUser Long loginUserId, @RequestBody FeedUpdateDTO feedUpdateDTO) {
		return Result.createSuccessData(feedService.updateFeed(loginUserId, feedUpdateDTO));
	}

	@ApiOperation("屏蔽動態或者用戶")
	@PostMapping(value = "/shield")
	public Result<Boolean> shield(@ApiIgnore @LoginUser Long loginUserId,@RequestBody LifeBlackDTO lifeBlackDTO) {
		lifeBlackDTO.setUserId(loginUserId);
		return Result.status(feedBlackService.saveFeedBlack(lifeBlackDTO));
	}

	@ApiOperation("是否屏蔽用戶")
	@GetMapping(value = "/isBlack/{friendId}")
	public Result<Boolean> isBlack(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long friendId) {
		return Result.data(feedBlackService.isBlack(loginUserId, friendId));
	}

	@ApiOperation("解除屏蔽")
	@PostMapping(value = "/removeBlack/{friendId}")
	public Result<Boolean> removeBlack(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long friendId) {
		return Result.data(feedBlackService.removeBlack(loginUserId, friendId));
	}

	@ApiOperation("分享")
	@PostMapping(value = "/share/{feedId}")
	public Result<Boolean> shareLife(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long feedId, @RequestParam String data) {
		int count;
		try {
			count = Func.toInt(DesUtil.decryptFormBase64(data, lifeConfig.getLifeSecretKey()), 1);
		} catch (Exception e) {
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.data(feedService.updateShareNumber(loginUserId, feedId, count));
	}
}
