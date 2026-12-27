package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.dto.VoiceChatUserDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.service.VoiceChatUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * <p>
 * 声聊主播 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
@RestController
@RequestMapping("/voiceChatUser")

@Api(tags = "声聊主播")
public class VoiceChatUserController {

    @Autowired
    private VoiceChatUserService voiceChatUserService;

    @Login
    @ApiOperation("提交声聊主播信息")
    @PostMapping("/submit")
    @ResponseBody
    public Result submit(@ApiIgnore @LoginUser Long loginUserId, @RequestBody VoiceChatUserDTO voiceChatUserDTO) {
        boolean success = voiceChatUserService.submitVoiceChatUser(voiceChatUserDTO, loginUserId);
        return success ? Result.createSimpleSuccess(TipConstant.SUCCESS) : Result.createFail(TipConstant.ERROR);
    }

    @Login
    @ApiOperation("获取声聊主播提交的信息")
    @GetMapping("/getSubmitInfo")
    @ResponseBody
    public Result<VoiceChatUserDTO> getSubmitInfo(@ApiIgnore @LoginUser Long loginUserId) {
        VoiceChatUserDTO userInfo = voiceChatUserService.getSubmitInfo(loginUserId);
        return Result.createSuccessData(userInfo);
    }
}
