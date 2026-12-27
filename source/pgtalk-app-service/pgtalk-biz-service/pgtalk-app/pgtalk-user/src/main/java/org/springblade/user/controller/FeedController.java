package org.springblade.user.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.user.model.dto.UserSearchDTO;
import org.springblade.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Optional;

@Api(tags = "朋友圈")
@RestController
@RequestMapping(value = "/feed", method = {RequestMethod.GET, RequestMethod.POST})
public class FeedController {

    @Autowired
    private UserService userService;

    @ApiOperation("修改朋友圈背景图片")
    @Login
    @RequestMapping("/changeBackImage")
    public Result changeBackImage(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "") String imgUrl) {
        boolean success = userService.updateFeedBackImage(loginUserId, imgUrl);
        if (success) {
			PGTalkUserCache.cleanCacheUser(loginUserId);
            return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @ApiOperation("获取朋友圈背景图片")
    @Login
    @RequestMapping("/getBackImage")
    public Result getBackImage(@ApiIgnore @LoginUser Long loginUserId, Long userId) {
		if (Func.isEmpty(userId)) {
			userId = loginUserId;
		}
		return Result.createSuccessData(Kv.create().set("feedBackImage", Optional.ofNullable(PGTalkUserCache.getImUser(userId)).map(ImUser::getFeedBackImage).orElse("")));
    }

	@Login
	@ApiOperation("life用户搜索")
	@PostMapping("/lifeUserSearch")
	public Result lifeUserSearch(@ApiIgnore @LoginUser Long loginUserId, @RequestBody UserSearchDTO dto) {
		return userService.lifeUserSearch(loginUserId, dto);
	}
}
