package org.springblade.operation.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.entity.ConsumerAppealRecord;
import org.springblade.im.user.entity.ImUser;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.operation.service.ConsumerAppealRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;


/**
 * 消费申诉
 *
 * @author Tyd
 * @date 2020/4/10 10:46
 */
@Api(tags = "消费申诉")
@Controller
@RequestMapping("/consumerAppeal")
@CrossOrigin(origins ="*")
public class ConsumerAppealController {

	@Autowired
	private ConsumerAppealRecordService consumerAppealRecordService;

	@Login
	@ApiOperation("提交反馈")
	@PostMapping("/saveConsumerAppeal")
	@ResponseBody
	public Result saveConsumerAppeal(@ApiIgnore @LoginUser Long loginUserId, @RequestBody ConsumerAppealRecord consumerAppealRecord) {
		consumerAppealRecord.setUserId(loginUserId);
		return consumerAppealRecordService.saveConsumerAppeal(consumerAppealRecord);
	}

	@Login
	@ApiOperation("申诉记录")
	@GetMapping("/consumerAppealRecord")
	@ResponseBody
	public Result<PgPage<ConsumerAppealRecord>> consumerAppealRecord(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "1") int pageNo) {
		return consumerAppealRecordService.getConsumerAppealRecord(loginUserId, pageNo);
	}
}
