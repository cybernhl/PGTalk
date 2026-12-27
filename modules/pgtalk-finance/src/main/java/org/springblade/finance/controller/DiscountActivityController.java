package org.springblade.finance.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.finance.service.DiscountActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

/**
 * 消费优惠活动
 *
 * @author Tyd
 * @date 2020/12/08 15:27
 */
@Api(tags = "消费优惠活动")
@Controller
@RequestMapping("/discountActivity")
public class DiscountActivityController {

    @Autowired
    private DiscountActivityService discountActivityService;

    @Login
    @ApiOperation("优惠活动入口")
    @PostMapping("/main")
    @ResponseBody
    public Result main() {
        return discountActivityService.getDiscountActivityMain();
    }

    @Login
    @ApiOperation("优惠活动列表")
    @PostMapping("/list")
    @ResponseBody
    public Result<PgPage<Map<String,Object>>> getDiscountActivityBusinessList(@RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "") String name) {
        return discountActivityService.getDiscountActivityBusinessList(name, pageNo);
    }
}
