package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.FansDetailDTO;
import org.springblade.live.model.dto.FansListDTO;
import org.springblade.live.model.dto.SubscribeDTO;
import org.springblade.live.service.LiveFansService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-01-20
 */
@Api(tags = "直播关注处理类")
@Controller

@RequestMapping("/liveFans")
public class LiveFansController {

    @Autowired
    private LiveFansService liveFansService;

    @Login
    @ApiOperation("关注")
    @PostMapping("/subscribe")
    @ResponseBody
    public Result subscribe(@ApiIgnore @LoginUser Long loginUserId, @Valid @RequestBody SubscribeDTO subscribeDTO) {
        if (loginUserId.longValue() == subscribeDTO.getLiveUserId()) {
            return Result.createFail(TipConstant.ERROR);
        }
        return liveFansService.subscribe(loginUserId, subscribeDTO);
    }

    @Login
    @ApiOperation("获取粉丝列表")
    @GetMapping("/getFansList")
    @ResponseBody
    public Result getFansList(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
        List<Map<String, Object>> list = liveFansService.getFansList(loginUserId, pageDTO);
        return Result.createSimpleSuccess(list);
    }

    @Login
    @ApiOperation("获取粉丝数量")
    @GetMapping("/getFansCount")
    @ResponseBody
    public Result<Integer> getFansCount(FansDetailDTO fansDetailDTO) {
        Integer count = liveFansService.getFansCount(fansDetailDTO);
        return Result.createSuccessData(count);
    }
}
