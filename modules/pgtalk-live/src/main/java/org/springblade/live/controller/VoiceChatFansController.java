package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.vo.VoiceChatSubscribe;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.FansListDTO;
import org.springblade.live.model.vo.VoiceChatSubscribeCountVO;
import org.springblade.live.model.vo.VoiceChatUserInfoVO;
import org.springblade.live.service.VoiceChatFansService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
@RestController
@RequestMapping("/voiceChatFans")

@Api(tags = "声聊追踪")
public class VoiceChatFansController {

    @Autowired
    private VoiceChatFansService voiceChatFansService;

    @ApiOperation("追踪主播")
    @Login
    @GetMapping("/subscribe/{userId}")
    public Result subscribe(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long userId) {
        boolean success = voiceChatFansService.subscribe(userId, loginUserId);
        if (success) {
            return Result.createSimpleSuccess(TipConstant.SUCCESS);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @ApiOperation("取消主播追踪")
    @Login
    @GetMapping("/unSubscribe/{userId}")
    public Result unSubscribe(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long userId) {
        boolean success = voiceChatFansService.unSubscribe(userId, loginUserId);
        if (success) {
            return Result.createSimpleSuccess(TipConstant.SUCCESS);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @ApiOperation("获取追踪列表")
    @Login
    @GetMapping("/getSubscribeList")
    public Result<List<VoiceChatSubscribe>> getSubscribeList(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
        List<VoiceChatSubscribe> list  = voiceChatFansService.getSubscribeList(pageDTO,loginUserId);
        return Result.createSuccessData(list);
    }


    @ApiOperation("点击头像查看主播")
    @Login
    @GetMapping("/getUserInfo/{voiceChatUserId}")
    public Result<VoiceChatUserInfoVO> getUserInfo(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long voiceChatUserId) {
        VoiceChatUserInfoVO vo = voiceChatFansService.getUserInfo(loginUserId,voiceChatUserId);
        return Result.createSuccessData(vo);
    }


    @Login
    @ApiOperation("获取粉丝列表")
    @GetMapping("/getFansList")
    @ResponseBody
    public Result getFansList(@ApiIgnore @LoginUser Long loginUserId, FansListDTO fansListDTO) {
        List<Map<String, Object>> list = voiceChatFansService.getFansList(loginUserId, fansListDTO);
        return Result.createSimpleSuccess(list);
    }

	@Login
	@ApiOperation("获取追踪数量")
	@GetMapping("/getSubscribeCount")
	@ResponseBody
    public Result<VoiceChatSubscribeCountVO> getSubscribeCount (@ApiIgnore @LoginUser Long loginUserId) {
		VoiceChatSubscribeCountVO subscribeCount = voiceChatFansService.getSubscribeCount(loginUserId);
		return Result.createSuccessData(subscribeCount);
	}
}
