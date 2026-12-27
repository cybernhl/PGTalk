package org.springblade.operation.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.operation.entity.FeedbackRecord;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.operation.service.FeedbackRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;


/**
 * 问题反馈
 *
 * @author Tyd
 * @date 2020/4/10 10:46
 */
@Api(tags = "问题反馈")
@Controller
@RequestMapping("/feedback")
@CrossOrigin(origins ="*")
public class FeedbackController {

	@Autowired
	private FeedbackRecordService feedbackRecordService;
	@Autowired
	private IAppUserClient userClient;

	@ApiOperation("H5问题反馈页面")
	@GetMapping("/index")
	public String feedback(ModelMap model) {
		return "feedback";
	}

	@ApiOperation("App提交问题反馈")
	@Login
	@PostMapping("/appSave")
	@ResponseBody
	public Result saveAppFeedback(@ApiIgnore @LoginUser Long loginUserId, @RequestBody FeedbackRecord feedback) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		feedback.setUserId(loginUserId);
		feedback.setPhone(user.getMobile());
		feedback.setName(user.getNickName());
		return feedbackRecordService.saveAppFeedback(feedback);
	}

	@ApiOperation("H5提交问题反馈")
	@PostMapping("/save")
	@ResponseBody
	public Result saveH5Feedback(FeedbackRecord feedback) {
		return feedbackRecordService.saveH5Feedback(feedback);
	}
}
