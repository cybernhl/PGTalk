package org.springblade.feed.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.MongoPage;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.feed.service.FeedCommentService;
import org.springblade.feed.service.FeedPraiseService;
import org.springblade.feed.service.FeedService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.feed.dto.FeedAddDTO;
import org.springblade.im.feed.entity.Feed;
import org.springblade.im.feed.vo.FeedDetailVO;
import org.springblade.mongo.model.document.FeedDocVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.HashMap;
import java.util.Map;

@Api(tags = "朋友圈")
@RestController
@RequestMapping(value = "/feed", method = {RequestMethod.GET, RequestMethod.POST})
public class FeedController {

    @Autowired
    private FeedService imFeedService;
    @Autowired
    private FeedCommentService feedCommentService;
    @Autowired
    private FeedPraiseService feedPraiseService;


    @ApiOperation("获取朋友圈相册")
    @Login
    @RequestMapping("/getFeedAlbum")
    public Result getFeedAlbum(@RequestParam(defaultValue = "0") long destId) {
        Map<String,Object> map = imFeedService.getFeedAlbum(destId);
        if (map == null) {
            map = new HashMap<>();
        }
        return Result.createSuccessData(map);
    }

    @ApiOperation("发布朋友圈")
    @Login
    @RequestMapping("/addFeed")
    public Result<FeedDocVo> addFeed(@ApiIgnore @LoginUser Long loginUserId, FeedAddDTO feedAddDTO) {
		feedAddDTO.setUserId(loginUserId);
		feedAddDTO.setReward(true);
        Feed feed = imFeedService.addFeed(feedAddDTO);
        if (loginUserId > 0 && feed != null && feed.getId() > 0) {
            return Result.createSuccessData(imFeedService.getOneFeed(feed.getId(), loginUserId));
        } else {
            return Result.createFail(TipConstant.ERROR);
        }
    }

	@ApiOperation("发布Life")
	@Login
	@PostMapping("/addLife")
	public Result<FeedDocVo> addLife(@ApiIgnore @LoginUser Long loginUserId, @RequestBody FeedAddDTO feedAddDTO) {
		feedAddDTO.setUserId(loginUserId);
		feedAddDTO.setReward(true);
		Feed feed = imFeedService.addFeed(feedAddDTO);
		if (loginUserId > 0 && feed != null && feed.getId() > 0) {
			return Result.createSuccessData(imFeedService.getOneFeed(feed.getId(), loginUserId));
		} else {
			return Result.createFail(TipConstant.ERROR);
		}
	}

    @ApiOperation("发表评论")
    @Login
    @RequestMapping("/addFeedComment")
    public Result addFeedComment(
            @RequestParam(defaultValue = "0") long feedId, String text, @ApiIgnore @LoginUser Long loginUserId,
            @RequestParam(defaultValue = "0") long replyId) {
        if (feedId == 0 || loginUserId == 0 || text == null) {
            return Result.createFail(TipConstant.PARAMS_INCORRECT);
        }
        return feedCommentService.addFeedComment(feedId, text, loginUserId, replyId);
    }

    @ApiOperation("点赞")
    @Login
    @RequestMapping("/addFeedPraise")
    public Result addFeedPraise(
            @RequestParam(defaultValue = "0") long feedId, @ApiIgnore @LoginUser Long loginUserId) {
        if (feedId == 0 || loginUserId == 0) {
            return Result.createFail(TipConstant.PARAMS_INCORRECT);
        }
        return feedPraiseService.addFeedPraise(feedId, loginUserId);
    }

	@ApiOperation("根據朋友圈ID獲取点赞用戶")
	@Login
	@PostMapping("/getPraiseUserList")
	public Result getPraisePersonList(@RequestParam("feedId") long feedId, PageDTO pageDTO){
		if (feedId == 0){
			return Result.createFail(TipConstant.PARAMS_INCORRECT);
		}
		return Result.data(feedPraiseService.getPraisePersonList(feedId,pageDTO));
	}

	@ApiOperation("根據朋友圈ID獲取評論用戶")
	@Login
	@PostMapping("/getFeedCommentList")
	public Result getFeedCommentList(@RequestParam("feedId") long feedId, PageDTO pageDTO){
		if (feedId == 0){
			return Result.createFail(TipConstant.PARAMS_INCORRECT);
		}
		return Result.data(feedCommentService.getFeedCommentList(feedId,pageDTO));
	}

    @ApiOperation("取消点赞")
    @Login
    @RequestMapping("/canclePraise")
    public Result canclePraise(
            @RequestParam(defaultValue = "0") long feedId, @ApiIgnore @LoginUser Long loginUserId) {
        if (feedId == 0 || loginUserId == 0) {
            return Result.createFail(TipConstant.PARAMS_INCORRECT);
        }
        return feedPraiseService.cancelPraise(feedId, loginUserId);
    }

    @ApiOperation("删除朋友圈")
    @Login
    @RequestMapping("/deleteFeed")
    public Result deleteFeed(
            @RequestParam(defaultValue = "0") long feedId, @ApiIgnore @LoginUser Long loginUserId) {
        if (feedId == 0 || loginUserId == 0) {
            return Result.createFail(TipConstant.PARAMS_INCORRECT);
        }
        imFeedService.deleteFeed(feedId, loginUserId);
        return Result.createSimpleSuccess(TipConstant.DEL_SUCCESS);
    }

    @ApiOperation("根据朋友圈ID获取单条朋友圈")
    @Login
    @RequestMapping("/getOneFeed")
    public Result getOneFeed(
            @RequestParam(defaultValue = "0") long feedId, @ApiIgnore @LoginUser Long loginUserId) {
        if (feedId == 0 || loginUserId == 0) {
            return Result.createFail(TipConstant.PARAMS_INCORRECT);
        }
		FeedDocVo feed = imFeedService.getOneFeedVo(feedId, loginUserId);
        if (feed == null) {
            return Result.createSimpleSuccess(0, TipConstant.FEED_IS_DEL);
        }
        return Result.createSuccessData(feed);
    }

    @ApiOperation("朋友圈")
    @Login
    @RequestMapping("/getFeed")
    public Result<MongoPage<FeedDocVo>> getFeed(
            @ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "1") int pageNo) {
        return Result.createSuccessData(imFeedService.getFeed(loginUserId, pageNo));
    }

    @Login
    @ApiOperation("我的朋友圈")
    @RequestMapping("/getMyFeed")
    public Result<MongoPage> getMyFeed(
            @ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long destId, @RequestParam(defaultValue = "1") int pageNo) {
		MongoPage page = new MongoPage();
		page.setPageNo(pageNo);
		if (loginUserId == destId || destId == 0) {
            page = imFeedService.getMyFeed(loginUserId, page);
        }
		return Result.createSuccessData(page);
       /* Friend friend = friendService.getFriendFromDatabase(destId, loginUserId, null);
        //  friend不给看user 的朋友圈
        int ufeedPriv = friend.getUfeedPriv() == null ? 0 : friend.getUfeedPriv();

        MongoPage page = new MongoPage();
        page.setPageNo(pageNo);
        if (ufeedPriv == 0) {
            page.setList(new ArrayList<>());
            return Result.createSuccessData(page);
        }
        page = imFeedService.getUserFeed(loginUserId, destId, page);
        return Result.createSuccessData(page);*/
    }

    @ApiOperation("获取我的朋友圈")
    @Login
    @RequestMapping("/getFriendFeed")
    public Result<PgPage<FeedDetailVO>> getFriendFeed(@ApiIgnore @LoginUser Long loginUserId,
										@RequestParam(defaultValue = "0") long friendId, @RequestParam(defaultValue = "1") int pageNo) {
        return Result.createSuccessData(imFeedService.getFriendFeed(loginUserId, friendId, pageNo));
    }

    @ApiOperation("获取朋友圈详情")
    @Login
    @RequestMapping("/getFeedDetail")
    public Result getFeedDetail(
            @RequestParam(defaultValue = "0") long feedId, @RequestParam(defaultValue = "0") long friendId, @ApiIgnore @LoginUser Long loginUserId) {
        if (feedId == 0 || friendId == 0 || loginUserId == 0) {
            return Result.createFail(TipConstant.PARAMS_INCORRECT);
        }
        FeedDetailVO feed = imFeedService.getFeedDetail(feedId, loginUserId, friendId);
        if (feed == null) {
            return Result.createSimpleSuccess(0, TipConstant.FEED_IS_DEL);
        }
        return Result.createSuccessData(feed);
    }

    @ApiOperation("设置我的朋友圈头像")
    @Login
    @RequestMapping("/setFeedAuth")
    public Result setFeedAuth(
            @ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long friendId,
            @RequestParam(defaultValue = "1") int priv, @RequestParam(defaultValue = "0") int direct) {
        if (imFeedService.setFeedAuth(loginUserId, friendId, priv, direct)) {
            return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @ApiOperation("搜索朋友圈")
    @Login
    @RequestMapping("/searchFeed")
    public Result<MongoPage> searchFeed(
            @ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long year,
            @RequestParam(defaultValue = "0") int month, @RequestParam(defaultValue = "1") int pageNo) {
        MongoPage page = imFeedService.searchFeed(loginUserId, year, month, pageNo);
        return Result.createSuccessData(page);
    }

    @ApiOperation("删除朋友圈评论")
    @Login
    @RequestMapping("/delFeedComment")
    public Result delFeedComment(
            @ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long commentId) {
        if (loginUserId > 0 && commentId > 0) {
            return feedCommentService.delFeedComment(loginUserId, commentId);
        }
        return Result.createFail(TipConstant.ERROR);
    }

	@ApiOperation("新展示熱門life")
	@Login
	@RequestMapping("/getNewSixHotLifeList")
	public Result getNewSixHotLifeList(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.data(imFeedService.getNewSixHotLifeList(loginUserId));
	}
}
