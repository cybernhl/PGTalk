package org.springblade.feed.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.feed.model.dto.RecommendUserPageDTO;
import org.springblade.feed.model.vo.OfficialStarInfoVO;
import org.springblade.feed.service.IOfficialStarService;
import org.springblade.feed.service.RecommendUserService;
import org.springblade.im.feed.vo.RecommendUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 名人堂 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-04-15
 */
@Slf4j

@Api(tags = "名人堂")
@RestController
@RequestMapping("/recommendUser")
public class RecommendUserController {

    @Autowired
    private RecommendUserService recommendUserService;
    @Autowired
    private IOfficialStarService officialStarService;

    @ApiOperation("获取推荐列表")
    @Login
    @GetMapping("/getRecommendUserList")
    public Result<List<RecommendUserVO>> getRecommendUserList(@ApiIgnore @LoginUser Long loginUserId, RecommendUserPageDTO pageDTO) {
        return Result.createSuccessData(recommendUserService.getRecommendUserList(loginUserId, pageDTO));
    }

    @ApiOperation("官方標識")
    @GetMapping("/officialStar")
    public Result<Map<Integer, OfficialStarInfoVO>> officialStar() {
        return Result.createSuccessData(officialStarService.getOfficialStarMap());
    }
}
