package org.springblade.user.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserBehaviorLog;
import org.springblade.user.service.UserBehaviorLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.time.LocalDateTime;

/**
 * 日志
 *
 * @author Tyd
 * @date 2021/01/28 16:53
 */
@Api(tags = "日志")
@Controller
@RequestMapping("/userLog")

public class LogController {

    @Autowired
    private UserBehaviorLogService userBehaviorLogService;

    @Login
    @ApiOperation("上传")
    @PostMapping("/upload")
    @ResponseBody
    public Result upload(@ApiIgnore @LoginUser Long loginUserId, @RequestBody UserBehaviorLog userBehaviorLog) {
        userBehaviorLog.setUserId(loginUserId);
        userBehaviorLog.setCreateTime(LocalDateTime.now());
        userBehaviorLogService.save(userBehaviorLog);
        return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }
}
