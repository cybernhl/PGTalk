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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.activity.dto.ReligiousBlessingRecordDTO;
import org.springblade.im.activity.entity.ReligiousBlessingRecord;
import org.springblade.im.excel.ReligiousBlessingRecordExcelVo;
import org.springblade.im.mq.producer.ProducerManger;
import org.springblade.im.service.IReligiousBlessingRecordService;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.util.MessageFactory;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 宗教祈福記錄 控制器
 *
 * @author BladeX
 * @since 2022-01-06
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/religiousblessingrecord")
@Api(value = "宗教祈福記錄", tags = "宗教祈福記錄接口")
public class ReligiousBlessingRecordController extends BladeController {

	private final IReligiousBlessingRecordService religiousBlessingRecordService;

	private MessageFactory msgFactory;

	private ProducerManger producerManger;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入religiousBlessingRecord")
	public R<ReligiousBlessingRecord> detail(ReligiousBlessingRecord religiousBlessingRecord) {
		ReligiousBlessingRecord detail = religiousBlessingRecordService.getOne(Condition.getQueryWrapper(religiousBlessingRecord));
		return R.data(detail);
	}

	/**
	 * 分页 宗教祈福記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "宗教祈福記錄", notes = "传入religiousBlessingRecord")
	public R<IPage<ReligiousBlessingRecord>> list(@ApiIgnore @RequestParam Map<String, Object> religiousBlessingRecord, Query query) {
		IPage<ReligiousBlessingRecord> pages = religiousBlessingRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(religiousBlessingRecord, ReligiousBlessingRecord.class).lambda().orderByDesc(ReligiousBlessingRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 修改 宗教祈福記錄
	 */
    @ApiLog("上傳點燈信息")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "上傳點燈信息", notes = "传入religiousBlessingRecord")
	public R update(@Valid @RequestBody ReligiousBlessingRecordDTO religiousBlessingRecord) {
		religiousBlessingRecord.setLightUp(YesNoEnum.是.getCode());
		religiousBlessingRecord.setLightUpTime(LocalDateTime.now());
		boolean update = religiousBlessingRecordService.updateById(religiousBlessingRecord);
		if (update) {
			ImUser user = PGTalkUserCache.getImUser(religiousBlessingRecord.getUserId());
			ImMessage msg = msgFactory.religiousBlessingLightUpNotice(user, religiousBlessingRecord.getId(), religiousBlessingRecord.getTempleId(), religiousBlessingRecord.getLightName(), religiousBlessingRecord.getOrderNo(), religiousBlessingRecord.getBlessContent(), religiousBlessingRecord.getBlessingName(), religiousBlessingRecord.getLightUpImg(), religiousBlessingRecord.getThankImg());
			producerManger.sendForwardAndStoreMsg(msg, user.getId());
		}
		return R.status(update);
	}

    /**
     * 导出 宗教祈福記錄
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入religiousBlessingRecord")
    public void export(ReligiousBlessingRecord religiousBlessingRecord, HttpServletResponse response) {
        List<ReligiousBlessingRecordExcelVo> list = religiousBlessingRecordService.exportReligiousBlessingRecord(religiousBlessingRecord);
        ExcelUtil.export(response, "宗教祈福記錄" + DateUtil.time(), "宗教祈福記錄", list, ReligiousBlessingRecordExcelVo.class);
    }

}
