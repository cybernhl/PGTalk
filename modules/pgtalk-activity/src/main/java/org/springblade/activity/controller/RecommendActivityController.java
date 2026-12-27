package org.springblade.activity.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.activity.model.dto.RecommendActivitySearchDTO;
import org.springblade.activity.service.RecommendActivityRecordService;
import org.springblade.activity.service.RecommendActivityStatisticsService;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;


/**
 * 推荐活动
 *
 * @author Tyd
 * @date 2020/4/10 10:46
 */
@Api(tags = "推荐活动")
@Controller
@RequestMapping("/recommendActivity")
@CrossOrigin(origins ="*")
public class RecommendActivityController {

    @Autowired
    private RecommendActivityRecordService recommendActivityRecordService;
    @Autowired
    private RecommendActivityStatisticsService recommendActivityStatisticsService;

    @Login
    @ApiOperation("推荐活动奖金汇总")
    @GetMapping("/activityCollect")
    @ResponseBody
    public Result getRecommendActivityCollect(@ApiIgnore @LoginUser Long loginUserId) {
        return recommendActivityRecordService.getRecommendActivityCollect(loginUserId);
    }

    @Login
    @ApiOperation("推荐活动明细")
    @PostMapping("/recommendActivityStatistics")
    @ResponseBody
    public Result recommendActivityStatistics(@ApiIgnore @LoginUser Long loginUserId, @RequestBody RecommendActivitySearchDTO recommendActivitySearchDTO) {
        recommendActivitySearchDTO.setUserId(loginUserId);
        return recommendActivityStatisticsService.recommendActivityStatistics(recommendActivitySearchDTO);
    }
}
