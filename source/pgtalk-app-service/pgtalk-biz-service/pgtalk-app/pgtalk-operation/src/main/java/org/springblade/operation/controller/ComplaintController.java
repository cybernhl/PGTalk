package org.springblade.operation.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.utils.Result;
import org.springblade.im.operation.entity.ComplaintRecord;
import org.springblade.im.user.entity.ImUser;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.operation.service.ComplaintRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;


/**
 * 投诉
 *
 * @author Tyd
 * @date 2020/4/10 10:46
 */
@Api(tags = "投诉")
@Controller
@RequestMapping("/complaint")
@CrossOrigin(origins ="*")
public class ComplaintController {

	@Autowired
	private ComplaintRecordService complaintRecordService;

	@ApiOperation("提交投诉")
	@Login
	@PostMapping("/save")
	@ResponseBody
	public Result saveComplaint(@ApiIgnore @LoginUser Long loginUserId, @RequestBody ComplaintRecord complaint) {
		complaint.setUserId(loginUserId);
		return complaintRecordService.saveComplaintRecord(complaint);
	}

	@ApiOperation("投诉类型")
	@GetMapping("/getMain")
	@ResponseBody
	public Result getMain(@ApiIgnore @LoginUser Long loginUserId) {
		return complaintRecordService.getComplaintType();
	}
}
