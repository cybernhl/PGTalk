package org.springblade.im.controller;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.service.IndexService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页
 *
 * @author Tyd
 * @date 2020/12/22 15:23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/index")
@Api(value = "首页", tags = "首页")
public class IndexController {

	private IndexService indexService;

	/**
	 * 系统通知
	 */
	@GetMapping("/notice")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "系统通知")
	public R notice() {
		return indexService.sysNotice();
	}

}
