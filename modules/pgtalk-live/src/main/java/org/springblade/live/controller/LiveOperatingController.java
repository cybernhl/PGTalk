package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.live.model.dto.OperatorDTO;
import org.springblade.live.service.LiveKickService;
import org.springblade.live.service.LiveMuteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;


/**
 * 直播操作
 *
 * @author Tyd
 * @date 2021-01-16 16:33
 */
@Api(tags = "直播操作")
@Controller
@RequestMapping("/operating")
@CrossOrigin(origins ="*")
public class LiveOperatingController {

    @Autowired
    private LiveKickService liveKickService;

    @Autowired
    private LiveMuteService liveMuteService;

    @Login
    @ApiOperation("禁言")
    @PostMapping("/mute")
    @ResponseBody
    public Result mute(@ApiIgnore @LoginUser Long loginUserId, @RequestBody OperatorDTO dto) {
        return liveMuteService.mute(loginUserId, dto);
    }

    @Login
    @ApiOperation("取消禁言")
    @PostMapping("/cancelMute")
    @ResponseBody
    public Result cancelMute(@ApiIgnore @LoginUser Long loginUserId, @RequestBody OperatorDTO dto) {
        return liveMuteService.cancelMute(loginUserId, dto);
    }

    @Login
    @ApiOperation("踢人")
    @PostMapping("/kick")
    @ResponseBody
    public Result kick(@ApiIgnore @LoginUser Long loginUserId, @RequestBody OperatorDTO dto) {
        return liveKickService.kick(loginUserId, dto);
    }

    @Login
    @ApiOperation("取消踢人")
    @PostMapping("/cancelKicking")
    @ResponseBody
    public Result cancelKicking(@ApiIgnore @LoginUser Long loginUserId, @RequestBody OperatorDTO dto) {
        return liveKickService.cancelKicking(loginUserId, dto);
    }

    @Login
    @ApiOperation("获取拉黑列表")
    @PostMapping("/getBlackList")
    @ResponseBody
    public Result getBlackList(@ApiIgnore @LoginUser Long loginUserId, @RequestBody OperatorDTO dto) {
        return liveKickService.getBlackList(loginUserId, dto);
    }

}
