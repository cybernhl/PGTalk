package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.dto.LiveIncomeDetail;
import org.springblade.im.live.enums.LiveCurrencyType;
import org.springblade.im.live.vo.LiveWithdrawListVO;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.LiveWithdrawDTO;
import org.springblade.live.model.dto.LiveWithdrawSearchDTO;
import org.springblade.live.service.LiveWithdrawService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;

/**
 * 直播收益
 *
 * @author Tyd
 * @date 2021/01/20 10:31
 */
@Api(tags = "直播收益")
@Controller
@RequestMapping("/liveIncome")
@CrossOrigin(origins ="*")
public class LiveIncomeController {

    @Autowired
    private LiveWithdrawService liveWithdrawService;

    @Login
    @ApiOperation("提现")
    @PostMapping("/withdraw")
    @ResponseBody
	@RedisLock(value = "LiveWithdrawLock:", param = "#loginUserId")
	public Result withdraw(@ApiIgnore @LoginUser Long loginUserId, @Valid @RequestBody LiveWithdrawDTO dto) {
        if (dto.getWithdrawType() == null) {
            dto.setWithdrawType(0);
        }
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		return liveWithdrawService.withdraw(user, dto);
    }

    @Login
    @ApiOperation("收益详情")
    @RequestMapping("/detail")
    @ResponseBody
    public Result detail(@ApiIgnore @LoginUser Long loginUserId, @Valid LiveIncomeDetail liveIncomeDetail) {
    	if (liveIncomeDetail.getCurrencyType() == null) {
    		liveIncomeDetail.setCurrencyType(LiveCurrencyType.PGP.getCode());
		}
        return liveWithdrawService.liveIncome(loginUserId,liveIncomeDetail.getWithdrawType(),liveIncomeDetail.getCurrencyType());
    }

	@Login
	@ApiOperation("收益信息")
	@RequestMapping("/incomeInfo")
	@ResponseBody
	public Result incomeInfo(@ApiIgnore @LoginUser Long loginUserId, @Valid LiveIncomeDetail liveIncomeDetail) {
		return liveWithdrawService.liveIncome(loginUserId,liveIncomeDetail.getWithdrawType(),liveIncomeDetail.getCurrencyType());
	}

    @Login
    @ApiOperation("提现记录")
    @PostMapping("/getLiveWithdrawList")
    @ResponseBody
    public Result<PgPage<LiveWithdrawListVO>> getLiveWithdrawList(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LiveWithdrawSearchDTO dto) {
        if (dto.getWithdrawType() == null) {
			// 默认直播类型
            dto.setWithdrawType(0);
        }
        return liveWithdrawService.getLiveWithdrawList(loginUserId, dto);
    }


}
