/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.google.common.collect.Lists;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.enums.AnnouncementType;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.service.IAnnouncementMessageService;
import org.springblade.im.service.IAnnouncementService;
import org.springblade.im.operation.vo.AnnouncementVO;
import org.springblade.im.wrapper.AnnouncementWrapper;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 公告管理 控制器
 *
 * @author BladeX
 * @since 2020-04-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/announcement")
@Api(value = "公告管理", tags = "公告管理接口")
public class AnnouncementController extends BladeController {

	private IAnnouncementService announcementService;

	private IAnnouncementMessageService announcementMessageService;

	BladeRedis bladeRedis;


	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入announcement")
	public R<AnnouncementVO> detail(Announcement announcement) {
		Announcement detail = announcementService.getOne(Condition.getQueryWrapper(announcement));
		return R.data(AnnouncementWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 公告管理
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "type_equal", value = "类型", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
	})
	@ApiOperation(value = "公告通知列表", notes = "传入announcement")
	public R<IPage<AnnouncementVO>> list(@RequestParam Map<String, Object> announcement, Query query) {
		Object type = announcement.get("type");
		IPage<Announcement> pages = announcementService.page(Condition.getPage(query), Condition.getQueryWrapper(announcement, Announcement.class).lambda()
			.in(Func.isEmpty(type), Announcement::getType, AnnouncementType.announcement()).orderByDesc(Announcement::getCreateTime));
		return R.data(AnnouncementWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 公告管理
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入announcement")
	public R<IPage<AnnouncementVO>> page(AnnouncementVO announcement, Query query) {
		IPage<AnnouncementVO> pages = announcementService.selectAnnouncementPage(Condition.getPage(query), announcement);
		return R.data(pages);
	}

	/**
	 * 新增 公告管理
	 */
	@ApiLog("新增 公告")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入announcement")
	public R save(@Valid @RequestBody Announcement announcement) {
		announcement.setOperator(AuthUtil.getUserName());
		return R.status(announcementService.save(announcement));
	}

	/**
	 * 修改 公告管理
	 */
	@ApiLog("修改 公告")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入announcement")
	public R update(@Valid @RequestBody Announcement announcement) {
		announcement.setOperator(AuthUtil.getUserName());
		Date publishTime = announcement.getPublishTime();
		boolean publishFlag = announcement.getPublishFlag() == 1;

		if (Func.isEmpty(publishTime)) {
			announcement.setPublishTime(DateUtil.now());
		}

		Announcement dbAnnouncement = announcementService.getById(announcement);
		if (dbAnnouncement == null) {
			return R.status(false);
		}
		boolean isOfficial = dbAnnouncement.getIsOfficial() != null && dbAnnouncement.getIsOfficial() == 1;

		boolean flag = false;
		if (Func.isEmpty(publishTime)) {
			if (publishFlag) {
				// 上架, 即刻发送
				if (dbAnnouncement.getSendType() == null || dbAnnouncement.getSendType() == 0) {
					if (dbAnnouncement.getPublishTime() == null) {
						dbAnnouncement.setPublishTime(new Date());
					}
					R r = announcementMessageService.doSendMsg(dbAnnouncement.getId(), publishFlag, isOfficial);
					flag = r.isSuccess();
				} else if (dbAnnouncement.getSendType() == 1) {
					// 上架，预约发送
					announcement.setStatus(0);
					flag = announcementService.updateById(announcement);
				}
			} else {
				// 下架
				R r = announcementMessageService.doSendMsg(dbAnnouncement.getId(), publishFlag, isOfficial);
				flag = r.isSuccess();
			}
		}
		return R.status(flag);
	}

	/**
	 * 新增或修改 公告管理
	 */
	@ApiLog("新增或修改 公告")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入announcement")
	public R submit(@Valid @RequestBody Announcement announcement) {
		// 修改
		if (announcement.getId() != null) {
			// 已经发送过的公告消息，要先下架才能修改
			if (announcement.getPublishFlag() == 1
				&& announcement.getStatus() == 1) {
				return R.status(false);
			}
		}
		if (announcement.getSendTime() == null) {
			announcement.setSendTime(new Date());
		}
		announcement.setOperator(AuthUtil.getUserName());
		return R.status(announcementService.saveOrUpdate(announcement));
	}


	/**
	 * 删除 公告管理
	 */
	@ApiLog("删除 公告")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		List<Long> list = Func.toLongList(ids);
		List<Announcement> announcements = announcementService.listByIds(list);
		for (Announcement announcement : announcements) {
			if (announcement.getIsOfficial() != null && announcement.getIsOfficial() == 1) {
				announcementMessageService.doSendMsg(announcement.getId(), false, announcement.getIsOfficial() == 1);
			}
		}
		return R.status(announcementService.removeByIds(Func.toLongList(ids)));
	}

}
