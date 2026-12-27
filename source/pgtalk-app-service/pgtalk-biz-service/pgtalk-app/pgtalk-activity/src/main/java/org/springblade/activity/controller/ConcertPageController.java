package org.springblade.activity.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.activity.service.IConcertActivityService;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 演唱會
 *
 * @author Tyd
 * @date 2022/02/09 13:49
 */
@Api(tags = "演唱會")
@Controller
@RequestMapping(value = "/concert")
public class ConcertPageController {

	@Autowired
	private IConcertActivityService concertActivityService;

	@ApiOperation("退款說明")
	@GetMapping("/refundDesc")
	public String detail(@RequestParam Long activityId, ModelMap modelMap) {
		ConcertActivity concertActivity = concertActivityService.getConcertActivity(activityId, IsEnable.enabled.getCode());
		modelMap.put("title", "申請退票");
		if (Func.isEmpty(concertActivity)) {
			modelMap.put("content", "該活動暫時不支持退票");
		} else {
			modelMap.put("content", concertActivity.getRefundDesc());
		}
		return "concertRefundInfo";
	}


}
