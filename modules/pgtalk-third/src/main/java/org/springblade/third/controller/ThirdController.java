package org.springblade.third.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.im.user.entity.UserAuths;
import org.springblade.im.user.feign.IUserThirdAuthClient;
import org.springblade.third.model.dto.ThirdOperateDTO;
import org.springblade.third.service.impl.ThirdAccountFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * <p>
 * 第三方 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-02-01
 */
@Api(tags = "第三方")
@Controller
@RequestMapping("/third")

public class ThirdController {

    @Autowired
    private ThirdAccountFactory thirdAccountFactory;
    @Autowired
    private IUserThirdAuthClient userThirdAuthClient;

    @Login
    @ApiOperation("用户是否绑定")
    @PostMapping("/{type}/isBind")
    @ResponseBody
    public Result<Integer> isBind(@PathVariable String type, @ApiIgnore @LoginUser Long loginUserId) {
		R<UserAuths> userThirdAuth = userThirdAuthClient.getUserThirdAuth(loginUserId, type);
        return Result.createSuccessData(userThirdAuth.isSuccess() ? 1 : 0);
    }

    @Login
    @ApiOperation("用户绑定")
    @PostMapping("/{type}/userBind")
    @ResponseBody
    public Result userBind(@PathVariable String type, @ApiIgnore @LoginUser Long loginUserId, @RequestBody ThirdOperateDTO thirdOperateDTO) {
        return thirdAccountFactory.getThirdApiService(type).userBind(loginUserId, thirdOperateDTO);
    }

    @Login
    @ApiOperation("用户解除绑定")
    @PostMapping("/{type}/userUnBind")
    @ResponseBody
    public Result userUnBind(@PathVariable String type, @ApiIgnore @LoginUser Long loginUserId) {
        return thirdAccountFactory.getThirdApiService(type).userUnBind(loginUserId);
    }

    @Login
    @ApiOperation("获取余额")
    @PostMapping("/{type}/getBalance")
    @ResponseBody
    public Result getBalance(@PathVariable String type, @ApiIgnore @LoginUser Long loginUserId) {
        return thirdAccountFactory.getThirdApiService(type).getBalance(loginUserId);
    }

    @Login
    @ApiOperation("充值")
    @PostMapping("/{type}/recharge")
    @ResponseBody
	@RedisLock(value = "ThirdRechargeLock:", param = "#loginUserId")
	public Result recharge(@PathVariable String type, @ApiIgnore @LoginUser Long loginUserId, @RequestBody ThirdOperateDTO dto) {
        return thirdAccountFactory.getThirdApiService(type).recharge(loginUserId, dto);
    }

}
