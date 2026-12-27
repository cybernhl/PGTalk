package org.springblade.im.controller;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.im.service.IMohistService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * 墨攻
 *
 * @author Tyd
 * @date 2020/12/21 11:48
 */
@RestController
@AllArgsConstructor
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
@RequestMapping("/imAdmin/mohist")
@Api(value = "墨攻", tags = "墨攻接口")
public class MohistController {

	private IMohistService mohistService;

	/**
	 * 查询
	 */
	@GetMapping("/query")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "查询")
	public R query() {
		return mohistService.query();
	}

	/**
	 * 开卡
	 */
	@GetMapping("/open")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "开卡", notes = "传入account")
	public R open(String account) {
		return mohistService.open(account);
	}

	/**
	 * 储值
	 */
	@GetMapping("/save")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "储值", notes = "传入money")
	public R save(BigDecimal money) {
		mohistService.save(money);
		return R.success("成功");
	}
}
