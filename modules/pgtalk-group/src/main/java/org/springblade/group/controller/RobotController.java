package org.springblade.group.controller;

import io.swagger.annotations.Api;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.group.service.GroupWelcomeService;
import org.springblade.group.service.RobotService;
import org.springblade.im.group.entity.GroupWelcome;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;

/***
 *
 * @ClassName: RobotController
 * @Description:群聊机器人对外接口
 * @author LN
 * @date 2018年10月18日
 */
@Api(tags = "机器人")
@Controller
@RequestMapping("/robot")
public class RobotController {

	@Autowired
	private RobotService robotService;

	@Autowired
	private GroupWelcomeService groupWelcomeService;

	/***
	 * 开通机器人功能
	 *
	 * @Title: openRobot
	 * @param groupId
	 * @param userId
	 * @return
	 * @throws IOException
	 * @return ResponseData
	 * @author: LN
	 * @since: 2019年4月8日 下午5:43:15
	 */
	@RequestMapping(value = "/openRobot", method = RequestMethod.POST)
	@ResponseBody
	public Result openRobot(@RequestParam(value = "groupId", defaultValue = "0") Long groupId,
							@RequestParam(value = "userId", defaultValue = "0") Long userId) throws IOException {
		return robotService.openRobot(groupId, userId);
	}

	/***
	 * 关闭群聊机器人
	 *
	 * @Title: closeRobot
	 * @param groupId
	 * @param userId
	 * @return
	 * @throws IOException
	 * @return ResponseData
	 * @author: LN
	 * @since: 2019年4月8日 下午5:43:24
	 */
	@RequestMapping(value = "/closeRobot", method = RequestMethod.POST)
	@ResponseBody
	public Result closeRobot(@RequestParam(value = "groupId", defaultValue = "0") Long groupId,
							 @RequestParam(value = "userId", defaultValue = "0") Long userId) throws IOException {
		return robotService.closeRobot(groupId, userId);
	}

	/***
	 * 设置欢迎语
	 *
	 * @Title: setWelcome
	 * @param groupId
	 * @param userId
	 * @param welcome
	 * @return
	 * @return ResponseData
	 * @author: LN
	 * @since: 2019年4月8日 下午5:43:42
	 */
	@RequestMapping(value = "/setWelcome", method = RequestMethod.POST)
	@ResponseBody
	public Result setWelcome(@RequestParam(value = "groupId", defaultValue = "0") Long groupId,
							 @RequestParam(value = "userId", defaultValue = "0") Long userId,
							 @RequestParam(value = "welcome", defaultValue = "") String welcome) {
		return robotService.setWelcome(groupId, userId, welcome);
	}

	/***
	 * 取消欢迎语
	 *
	 * @Title: cancelWelcome
	 * @param groupId
	 * @param userId
	 * @return
	 * @return ResponseData
	 * @author: LN
	 * @since: 2019年4月8日 下午5:43:49
	 */
	@RequestMapping(value = "/cancelWelcome", method = RequestMethod.POST)
	@ResponseBody
	public Result cancelWelcome(@RequestParam(value = "groupId", defaultValue = "0") Long groupId,
								@RequestParam(value = "userId", defaultValue = "0") Long userId) {
		return robotService.cancelWelcome(groupId, userId);
	}

	/***
	 * 查询欢迎语列表
	 *
	 * @Title: getWelcomeList
	 * @param pageNo
	 * @param userId
	 * @return
	 * @return ResponseData
	 * @author: LN
	 * @since: 2019年4月8日 下午5:43:57
	 */
	@RequestMapping(value = "/getWelcomeList", method = RequestMethod.POST)
	@ResponseBody
	public Result<PgPage<GroupWelcome>> getWelcomeList(@RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
													   @RequestParam(value = "userId", defaultValue = "0") Long userId) {
		return Result.createSuccessData(groupWelcomeService.getWelcomeList(pageNo));
	}
}
