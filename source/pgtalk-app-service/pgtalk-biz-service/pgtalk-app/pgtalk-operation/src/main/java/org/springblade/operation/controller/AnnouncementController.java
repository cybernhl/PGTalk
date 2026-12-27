package org.springblade.operation.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.operation.service.AnnouncementService;
import org.springblade.operation.service.IAnnouncementMuteService;
import org.springblade.operation.service.IAnnouncementReadService;
import org.springblade.operation.service.NoticeUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;


/**
 * 公告
 *
 * @author Tyd
 * @date 2020/4/10 10:46
 */
@Api(tags = "公告")
@Controller
@RequestMapping("/announcement")
@CrossOrigin(origins ="*")
public class AnnouncementController {

	@Autowired
	private AnnouncementService announcementService;

	@Autowired
	private NoticeUserService noticeUserService;

	@Autowired
	private IAnnouncementReadService announcementReadService;

	@Autowired
	private IAnnouncementMuteService announcementMuteService;

	@Login
	@ApiOperation("公告列表")
	@PostMapping("/announcementList")
	@ResponseBody
	public Result announcementList(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") int type, int pageNo) {
		return announcementService.announcementList(loginUserId, type, pageNo);
	}

	@Login
	@ApiOperation("公告数量")
	@GetMapping("/announcementNum")
	@ResponseBody
	public Result announcementNum(@ApiIgnore @LoginUser Long loginUserId) {
		return announcementService.announcementNum(loginUserId);
	}

	@Login
	@ApiOperation("公告一键已读")
	@GetMapping("/read")
	@ResponseBody
	public Result read(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Integer type) {
		return announcementReadService.markRead(loginUserId, type);
	}

	@Login
	@ApiOperation("标记公告已读")
	@GetMapping("/readOne")
	@ResponseBody
	public Result readOne(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "") String anId) {
		if (StringUtils.isNotBlank(anId)) {
			noticeUserService.markRead(loginUserId, Long.parseLong(anId));
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createSimpleSuccess(TipConstant.ERROR);
	}

	@GetMapping("/index")
	public String index() {
		return "announcement";
	}

	@GetMapping("/detail")
	@ResponseBody
	public Result<Announcement> detail(@RequestParam(value = "anId") Long anId) {
		return announcementService.detail(anId);
	}

	@Login
	@ApiOperation("首页公告弹窗")
	@PostMapping("/announcementPopUps")
	@ResponseBody
	public Result announcementPopUps(@ApiIgnore @LoginUser Long loginUserId) {
		return announcementService.announcementPopUps(loginUserId);
	}

	@Login
	@ApiOperation("设置今日不提醒")
	@PostMapping("/setPopupReminder")
	@ResponseBody
	public Result setPopupReminder(@ApiIgnore @LoginUser Long loginUserId) {
		return announcementService.setPopupReminder(loginUserId);
	}

	@ApiOperation("獲取公告通知狀態")
	@GetMapping("/getAnnouncementNoticeStatus")
	@ResponseBody
	public Result getAnnouncementNoticeStatus(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Integer announcementType) {
		return announcementMuteService.getAnnouncementNoticeStatus(loginUserId, announcementType);
	}

	@ApiOperation("更新公告通知狀態")
	@GetMapping("/updateAnnouncementNoticeStatus")
	@ResponseBody
	public Result updateAnnouncementNoticeStatus(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Integer announcementType, @RequestParam(defaultValue = "0") Integer mute) {
		return announcementMuteService.updateAnnouncementNoticeStatus(loginUserId, announcementType, mute);
	}
}
