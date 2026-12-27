package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.model.excel.SpreadUserExcelVo;
import org.springblade.im.service.IUserService;
import org.springblade.im.user.vo.ImUserVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 推广用户
 *
 * @author Tyd
 * @date 2021/04/07 14:53
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/spreaduser")
@Api(value = "推广用户", tags = "推广用户接口")
public class SpreadUserController extends BladeController {

	private IUserService userService;

	@ApiLog("生成推广员")
	@GetMapping("/generateUser")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "生成推广员", notes = "传入生成数量")
	public void generateUser(@RequestParam Integer generateNum, HttpServletResponse response) {
		R generateUser = userService.generateUser(generateNum);
		if (generateUser.isSuccess()) {
			try {
				String fileName = "PGTalk-Spread.csv";
				String csv = generateUser.getData().toString();
				response.setContentType("application/vnd.ms-excel;charset=GBK");
				response.getWriter().write(csv);
				response.addHeader("Content-Disposition","attachment;filename="+fileName);
			} catch (IOException e) {
				log.error("下载推广员信息异常:{}", e.getMessage(), e);
			}
		}
	}

	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "nickName_like", value = "昵称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "mobile_like", value = "手机号", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_gt", value = "开始时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_lt", value = "结束时间", paramType = "query", dataType = "long"),
	})
	@ApiOperation(value = "用户列表", notes = "传入user")
	public R<IPage<ImUserVO>> list(@ApiIgnore @RequestParam Map<String, Object> user, Query query) {
		IPage<ImUserVO> pages = userService.selectSpreadUserList(Condition.getPage(query), user);
		return R.data(pages);
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =3)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "nickName_like", value = "昵称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "mobile_like", value = "手机号", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_gt", value = "开始时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_lt", value = "结束时间", paramType = "query", dataType = "long"),
	})
	@ApiOperation(value = "导出推广用户列表", notes = "传入user")
	public void export(@ApiIgnore @RequestParam Map<String, Object> user, HttpServletResponse response) {
		List<SpreadUserExcelVo> list = userService.exportSpreadUserList(user);
		ExcelUtil.export(response, "推廣用戶數據" + DateUtil.time(), "推廣用戶數據", list, SpreadUserExcelVo.class);
	}
}
