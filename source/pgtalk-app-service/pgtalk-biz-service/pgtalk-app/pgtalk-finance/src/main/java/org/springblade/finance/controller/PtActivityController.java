package org.springblade.finance.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.finance.model.vo.BusinessActivityVO;
import org.springblade.finance.service.BusinessPtActivityService;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 消费
 *
 * @author Tyd
 * @date 2021/03/19 16:46
 */
@Slf4j
@RestController
@RequestMapping("/ptActivity")

@Api(tags = "PT活动")
public class PtActivityController {

    @Autowired
    private BusinessPtActivityService businessPtActivityService;

    @Login
    @GetMapping("/getActivityInfo")
    @ResponseBody
    @ApiOperation("获取PT活动信息")
    public Result<BusinessActivityVO> getActivityInfo(@ApiIgnore @LoginUser Long loginUserId,@RequestParam() long destId) {
        BusinessActivityVO businessActivityVO =  businessPtActivityService.getActivityInfo(loginUserId,destId);
        return Result.createSuccessData(businessActivityVO);
    }
}
