package org.springblade.finance.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.service.TaxiTransactionRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.dto.PayAnalyzeDataDTO;
import org.springblade.im.finance.dto.PayOrderDTO;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import springfox.documentation.annotations.ApiIgnore;

/**
 * <p>
 * 的士 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-02-01
 */
@Api(tags = "的士")
@Controller
@RequestMapping("/taxi")

public class TaxiController {

    @Autowired
    private TaxiTransactionRecordService taxiTransactionRecordService;

    @Login
    @ApiOperation("解析交易")
    @PostMapping("/analyzeData")
    @ResponseBody
    public Result analyzeData(@ApiIgnore @LoginUser Long loginUserId, @RequestBody PayAnalyzeDataDTO dto) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		return taxiTransactionRecordService.analyzeData(user, dto);
    }

    @Login
    @ApiOperation("支付订单")
    @PostMapping("/pay")
    @ResponseBody
	@RedisLock(value = "TaxiPayOrder:", param = "#loginUserId")
	public Result payOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody PayOrderDTO dto) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        return taxiTransactionRecordService.payOrder(user, dto);
    }
}
