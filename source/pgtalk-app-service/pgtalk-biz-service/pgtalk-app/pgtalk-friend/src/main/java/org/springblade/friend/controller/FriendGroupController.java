package org.springblade.friend.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.utils.Result;
import org.springblade.friend.service.FriendGroupService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

/**
 * 好友分组管理
 *
 * @author Tyd
 * @date 2021/01/06 14:58
 */
@RestController
@RequestMapping(value = "/chat", method = {RequestMethod.GET, RequestMethod.POST})
@Api(tags = "好友分组管理")

@Slf4j
public class FriendGroupController {

    @Autowired
    private FriendGroupService friendGroupService;

    @Login
    @RequestMapping("/friendGroupCreate")
    @ApiOperation("新增好友分组")
    public Result friendGroupCreate(long userId, @RequestParam(defaultValue = "") String name) {
        if (StringUtils.isBlank(name)) {
            return Result.createFail(TipConstant.FRIEND_GROUP_NAME_EMPTY);
        }
        if (userId > 0 && StringUtils.isNotBlank(name)) {
            return friendGroupService.createFriendGroup(userId, name);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/friendGroupUpdateInfo")
    @ApiOperation("更新好友分组")
    public Result friendGroupUpdateInfo(long userId, long gid, @RequestParam(defaultValue = "") String name) {
        if (StringUtils.isBlank(name)) {
            return Result.createFail(TipConstant.FRIEND_GROUP_NAME_EMPTY);
        }
        if (userId > 0 && StringUtils.isNotBlank(name)) {
            return friendGroupService.updateFriendGroupInfo(userId, gid, name);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/friendGroupUpdateSort")
    @ApiOperation("更新好友分组排序")
    public Result friendGroupUpdateSort(long userId,
										@RequestParam(defaultValue = "0") long gid, @RequestParam(defaultValue = "-1") int sort) throws IOException {
        if (userId > 0 && sort >= 0 && gid > 0) {
            return friendGroupService.updateFriendGroupSort(userId, gid, sort);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/friendGroups")
    @ApiOperation("好友分组列表")
    public Result<Map<String,Object>> friendGroups(long userId) {
        return Result.createSuccessData(friendGroupService.getUserFriends(userId));
    }

    @Login
    @RequestMapping("/updateFriendGroup")
    @ApiOperation("更新好友分组")
    public Result updateFriendGroup(long userId, long destId, long gid) throws IOException {
        if (userId > 0 && destId >= 0 && gid > 0) {
            return friendGroupService.updateFriendGroup(userId, destId, gid);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/removeFriendGroup")
    @ApiOperation("删除分组")
    public Result removeFriendGroup(long userId, long gid) throws IOException {
        if (userId > 0 && gid > 0) {
            return friendGroupService.removeFriendGroup(userId, gid);
        }
        return Result.createFail(TipConstant.ERROR);
    }
}
