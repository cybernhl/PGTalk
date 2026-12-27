package org.springblade.friend.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.friend.model.vo.RecommendFriendVo;
import org.springblade.friend.service.FriendRecommendActivityService;
import org.springblade.friend.service.FriendRecommendRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 推荐好友活动
 *
 * @author Tyd
 * @date 2020/12/18 10:46
 */
@RestController
@RequestMapping("/recommendFriend")

@Api(tags = "推荐好友")
public class RecommendFriendController {

    @Autowired
    private FriendRecommendActivityService recommendActivityService;
    @Autowired
    private FriendRecommendRecordService friendRecommendRecordService;

    /**
     * 推荐好友列表
     */
    @Login
    @GetMapping("/friendList")
    @ApiOperation("获取推荐好友")
    public Result friendList(@ApiIgnore @LoginUser  Long loginUserId, Integer sex) {
        List list = recommendActivityService.getFriendRecommendList(loginUserId,sex);
        return Result.createSuccessData(list);
    }

    @Login
    @PostMapping("/requestFriend")
    @ApiOperation("添加好友")
    public Result requestFriend(@ApiIgnore @LoginUser  Long loginUserId, @RequestBody RecommendFriendVo recommendFriendVo) {
        List<Map<String,Object>> list = recommendActivityService.asyncAddFriendList(loginUserId, recommendFriendVo.getUserIds());
        return Result.createSuccessData(list);
    }

    @Login
    @GetMapping("/skipFriend")
    @ApiOperation("跳过好友")
    public Result skipFriend(@ApiIgnore @LoginUser Long loginUserId) {
        friendRecommendRecordService.saveRecommendFriendRecord(loginUserId,0L);
        return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }

	@Login
	@RequestMapping("/getShowRecommendFriend")
	@ResponseBody
	@ApiOperation("获取是否显示推荐好友")
	public Result<Map<String,Object>> getShowRecommendFriend (@ApiIgnore @LoginUser Long loginUserId) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		Map<String,Object> data = new HashMap<>();
		boolean showRecommendFriend = recommendActivityService.checkRecommendActivity(user.getId(), user.getCreateTime());
		data.put("showRecommendFriend", showRecommendFriend ? 1 : 0);
		return Result.data(data);
	}
}
