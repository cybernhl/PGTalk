package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.live.entity.VoiceChatPayTemplate;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.service.VoiceChatPayTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * <p>
 * 收费列表 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-03-22
 */
@RestController
@RequestMapping("/voiceChatPayTemplate")
@Api(tags = "声聊收费模板")
public class VoiceChatPayTemplateController {

    @Autowired
    private VoiceChatPayTemplateService templateService;

    @ApiOperation("收费列表")
    @Login
    @GetMapping("/payList/{payType}")
    public Result<List<VoiceChatPayTemplate>> payList(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Integer payType) {
        List<VoiceChatPayTemplate> list = templateService.payList(loginUserId, payType);
        return Result.createSuccessData(list);
    }
}
