package org.springblade.friend.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.friend.service.FriendMarkService;
import org.springblade.friend.service.UserMarkService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.friend.entity.UserMark;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 好友标签
 *
 * @author Tyd
 * @date 2021/01/06 15:21
 */
@RestController
@RequestMapping(value = "/chat", method = {RequestMethod.GET, RequestMethod.POST})
@Api(tags = "好友标签")

@Slf4j
public class FriendMarkController {

    @Autowired
    private UserMarkService userMarkService;
    @Autowired
    private FriendMarkService friendMarkService;

    @Login
    @RequestMapping("/userMarks")
    @ApiOperation("获取好友标签")
    public Result userMarks(@ApiIgnore @LoginUser Long loginUserId) {
        if (loginUserId > 0) {
            return Result.createSuccessData(userMarkService.userMarks(loginUserId));
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/removeMark")
    @ApiOperation("删除好友标签")
    public Result removeMark(@ApiIgnore @LoginUser Long loginUserId, long markId) {
        if (loginUserId > 0 && markId > 0) {
            if (userMarkService.removeById(markId)) {
                // 移除用户标签好友
                friendMarkService.deleteFriendMarkByMarkId(loginUserId, markId);
                return Result.createSimpleSuccess(TipConstant.DEL_SUCCESS);
            }
            return Result.createFail(TipConstant.ERROR);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/updateMark")
    @ApiOperation("更新好友标签")
    public Result updateMark(@ApiIgnore @LoginUser Long loginUserId, long markId, String markName, @RequestParam(defaultValue = "") String friendIds) {
        if (StringUtils.isBlank(markName)) {
            return Result.createFail(TipConstant.MARK_NAME_EMPTY);
        }
        if (loginUserId > 0 && markId > 0) {
            UserMark userMark = userMarkService.updateMark(loginUserId, markId, markName);
            if (userMark != null) {
                if (StringUtils.isNotBlank(friendIds)) {
                    // 先移除用户标签好友
                    friendMarkService.deleteFriendMarkByMarkId(loginUserId, markId);
                    String[] ids = friendIds.split(",");
                    for (String friendId : ids) {
                        try {
                            friendMarkService.addFriendToMark(loginUserId, markId, friendId);
                        } catch (Exception e) {
                            log.error(e.getMessage(), e);
                        }
                    }
                }
                return Result.createSuccessData(userMark);
            }
            return Result.createFail(TipConstant.ERROR);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/addMark")
    @ApiOperation("添加好友标签")
    public Result addMark(@ApiIgnore @LoginUser Long loginUserId, String markName, @RequestParam(defaultValue = "") String friendIds) {
        if (StringUtils.isBlank(markName)) {
            return Result.createFail(TipConstant.MARK_NAME_EMPTY);
        }
        if (loginUserId > 0) {
            UserMark userMark;
            try {
                userMark = userMarkService.addMark(loginUserId, markName);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.createFail(TipConstant.ERROR);
            }
            if (userMark != null) {
                if (StringUtils.isNotBlank(friendIds)) {
                    String[] ids = friendIds.split(",");
                    for (String friendId : ids) {
                        try {
                            friendMarkService.addFriendToMark(loginUserId, userMark.getMarkId(), friendId);
                        } catch (Exception e) {
                            log.error(e.getMessage(), e);
                        }
                    }
                }
                return Result.createSuccessData(userMark);
            }
            return Result.createFail(TipConstant.ERROR);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/addFriendMark")
    @ApiOperation("添加好友标签")
    public Result addFriendMark(@ApiIgnore @LoginUser Long loginUserId, long friendId, String markIds) {
		if (loginUserId > 0 && friendId > 0) {
			return friendMarkService.addFriendMark(loginUserId, friendId, markIds);
		}
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/addFriendToMark")
    public Result addFriendToMark(@ApiIgnore @LoginUser Long loginUserId, long markId, String friendIds) {
        if (StringUtils.isBlank(friendIds)) {
            return Result.createFail(TipConstant.PARAMS_EMPTY);
        }
        if (loginUserId > 0 && markId > 0) {
            try {
                // 先移除用户标签好友
                friendMarkService.deleteFriendMarkByMarkId(loginUserId, markId);
                boolean success = false;
                String[] idStrings = friendIds.split(",");
                for (String friendId : idStrings) {
                    try {
                        success = friendMarkService.addFriendToMark(loginUserId, markId, friendId);
                    } catch (Exception e) {
                        log.error(e.getMessage(), e);
                    }
                }
                if (success) {
                    return Result.createSimpleSuccess(TipConstant.ADD_SUCCESS);
                }
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.createFail(TipConstant.ERROR);
            }
            return Result.createFail(TipConstant.ERROR);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/userMarkFriend")
    public Result userMarkFriend(@ApiIgnore @LoginUser Long loginUserId, long markId) {
        if (loginUserId > 0 && markId > 0) {
            return Result.createSuccessData(friendMarkService.getUserMarkFriend(loginUserId, markId));
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/userFriendMark")
    public Result userFriendMark(@ApiIgnore @LoginUser Long loginUserId, long friendId) {
        if (loginUserId > 0 && friendId > 0) {
            return Result.createSuccessData(friendMarkService.getUserFriendMark(loginUserId, friendId));
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/removeMarkFriend")
    public Result removeMarkFriend(@ApiIgnore @LoginUser Long loginUserId, long friendId, long markId) {
        if (loginUserId > 0 && friendId > 0 && markId > 0) {
            if (friendMarkService.removeMarkFriend(loginUserId, markId, friendId) > 0) {
                return Result.createSimpleSuccess("移除成功");
            }
            return Result.createFail(TipConstant.ERROR);
        }
        return Result.createFail(TipConstant.ERROR);
    }
}
