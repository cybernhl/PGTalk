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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.operation.entity.AnnouncementMessage;
import org.springblade.im.operation.vo.AnnouncementMessageVO;
import org.springblade.im.service.IAnnouncementMessageService;
import org.springblade.im.service.IAnnouncementService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 *  控制器
 *
 * @author BladeX
 * @since 2021-01-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/announcementmessage")
@Api(value = "", tags = "接口")
public class AnnouncementMessageController extends BladeController {

	private final IAnnouncementMessageService announcementMessageService;

	private final IAnnouncementService announcementService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入announcementMessage")
	public R<AnnouncementMessage> detail(AnnouncementMessage announcementMessage) {
		AnnouncementMessage detail = announcementMessageService.getOne(Condition.getQueryWrapper(announcementMessage));
		return R.data(detail);
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入announcementMessage")
	public R<IPage<AnnouncementMessage>> list(AnnouncementMessage announcementMessage, Query query) {
		IPage<AnnouncementMessage> pages = announcementMessageService.page(Condition.getPage(query), Condition.getQueryWrapper(announcementMessage));
		return R.data(pages);
	}

	/**
	 * 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入announcementMessage")
	public R<IPage<AnnouncementMessageVO>> page(AnnouncementMessageVO announcementMessage, Query query) {
		IPage<AnnouncementMessageVO> pages = announcementMessageService.selectAnnouncementMessagePage(Condition.getPage(query), announcementMessage);
		return R.data(pages);
	}

	/**
	 * 新增
	 */
    @ApiLog("新增 ")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入announcementMessage")
	public R save(@Valid @RequestBody AnnouncementMessage announcementMessage) {
		return R.status(announcementMessageService.save(announcementMessage));
	}

	/**
	 * 修改
	 */
    @ApiLog("修改 ")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入announcementMessage")
	public R update(@Valid @RequestBody AnnouncementMessage announcementMessage) {
		return R.status(announcementMessageService.updateById(announcementMessage));
	}

	/**
	 * 新增或修改
	 */
    @ApiLog("新增或修改 ")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入announcementMessage")
	public R submit(@Valid @RequestBody AnnouncementMessage announcementMessage) {
		return R.status(announcementMessageService.saveOrUpdate(announcementMessage));
	}


	/**
	 * 删除
	 */
    @ApiLog("删除 ")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(announcementMessageService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/init")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "初始化")
	public R init() {
		List<Announcement> list = announcementService.lambdaQuery().eq(Announcement::getPublishFlag, 1).eq(Announcement::getStatus, 1).eq(Announcement::getIsOfficial, 0).list();
		AnnouncementMessage message = null;
		List<AnnouncementMessage> announcementMessageList = Lists.newArrayList();
		for (Announcement announcement : list) {
			final JSONObject content = new JSONObject();
			content.put("title", announcement.getTitle());
			content.put("subTitle", announcement.getSubTitle());
			content.put("content", announcement.getContent());
			content.put("cover", announcement.getCover());
			content.put("announcementType", announcement.getType());
			content.put("isOfficial", announcement.getIsOfficial());
			content.put("isUrl", announcement.getIsUrl());
			content.put("outerLink", announcement.getOuterLink());

			message = new AnnouncementMessage();
			message.setMsgId(IdWorker.get32UUID());
			message.setAnnouncementId(announcement.getId());
			message.setIsDelete(false);
			message.setContent(content.toJSONString());
			message.setSendTime(announcement.getSendTime().getTime());
			message.setAnnouncementType(announcement.getType());
			message.setFromType(9);
			if (announcement.getType() == 0) {
				message.setFromId(IMConstants.SYSTEM_ANNOUNCEMENT_ID);
				message.setFromName("系統公告");
				message.setImageIconUrl("https://cdn.pgtalk.com/upload/20210203/c0ece1a6872327ce5a3900b550de0298.jpg");
			}
			if (announcement.getType() == 1) {
				message.setFromId(IMConstants.BUSINESS_ANNOUNCEMENT_ID);
				message.setFromName("商家公告");
				message.setImageIconUrl("https://cdn.pgtalk.com/upload/20210203/c0ece1a6872327ce5a3900b550de0298.jpg");
			}
			if (announcement.getType() == 2) {
				message.setFromId(IMConstants.NEWS_ANNOUNCEMENT_ID);
				message.setFromName("PG新聞");
				message.setImageIconUrl("https://cdn.pgtalk.com/upload/20210203/c0ece1a6872327ce5a3900b550de0298.jpg");
			}
			if (announcement.getType() == 3) {
				message.setFromId(IMConstants.HOT_NEWS_ANNOUNCEMENT_ID);
				message.setFromName("熱門訊息");
				message.setImageIconUrl("https://cdn.pgtalk.com/upload/20210203/c0ece1a6872327ce5a3900b550de0298.jpg");
			}
			announcementMessageList.add(message);
			if (announcementMessageList.size() >= 500) {
				announcementMessageService.saveBatch(announcementMessageList);
				announcementMessageList.clear();
			}
		}
		if (announcementMessageList.size() > 0) {
			announcementMessageService.saveBatch(announcementMessageList);
		}
		return R.status(true);
	}
}
