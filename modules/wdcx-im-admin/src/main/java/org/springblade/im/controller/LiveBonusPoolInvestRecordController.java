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
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.LiveBonusPoolInvestRecordExcelVo;
import org.springblade.im.live.entity.LiveBonusPoolInvestRecord;
import org.springblade.im.live.vo.LiveBonusPoolInvestRecordVO;
import org.springblade.im.service.ILiveBonusPoolInvestRecordService;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 獎金池投入記錄 控制器
 *
 * @author BladeX
 * @since 2022-11-14
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/livebonuspoolinvestrecord")
@Api(value = "獎金池投入記錄", tags = "獎金池投入記錄接口")
public class LiveBonusPoolInvestRecordController extends BladeController {

	private final ILiveBonusPoolInvestRecordService liveBonusPoolInvestRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveBonusPoolInvestRecord")
	public R<LiveBonusPoolInvestRecord> detail(LiveBonusPoolInvestRecord liveBonusPoolInvestRecord) {
		LiveBonusPoolInvestRecord detail = liveBonusPoolInvestRecordService.getOne(Condition.getQueryWrapper(liveBonusPoolInvestRecord));
		return R.data(detail);
	}

	/**
	 * 分页 獎金池投入記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "獎金池投入記錄", notes = "传入liveBonusPoolInvestRecord")
	public R<IPage<LiveBonusPoolInvestRecord>> list(@ApiIgnore @RequestParam Map<String, Object> liveBonusPoolInvestRecord, Query query) {
		IPage<LiveBonusPoolInvestRecord> pages = liveBonusPoolInvestRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(liveBonusPoolInvestRecord, LiveBonusPoolInvestRecord.class).lambda().orderByDesc(LiveBonusPoolInvestRecord::getId));
		return R.data(pages);
	}

	/**
	 * 自定义分页 獎金池投入記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveBonusPoolInvestRecord")
	public R<IPage<LiveBonusPoolInvestRecordVO>> page(LiveBonusPoolInvestRecordVO liveBonusPoolInvestRecord, Query query) {
		IPage<LiveBonusPoolInvestRecordVO> pages = liveBonusPoolInvestRecordService.selectLiveBonusPoolInvestRecordPage(Condition.getPage(query), liveBonusPoolInvestRecord);
		return R.data(pages);
	}

	/**
	 * 新增 獎金池投入記錄
	 */
    @ApiLog("新增 獎金池投入記錄")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveBonusPoolInvestRecord")
	public R save(@Valid @RequestBody LiveBonusPoolInvestRecord liveBonusPoolInvestRecord) {
		return R.status(liveBonusPoolInvestRecordService.save(liveBonusPoolInvestRecord));
	}

	/**
	 * 修改 獎金池投入記錄
	 */
    @ApiLog("修改 獎金池投入記錄")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveBonusPoolInvestRecord")
	public R update(@Valid @RequestBody LiveBonusPoolInvestRecord liveBonusPoolInvestRecord) {
		return R.status(liveBonusPoolInvestRecordService.updateById(liveBonusPoolInvestRecord));
	}

	/**
	 * 新增或修改 獎金池投入記錄
	 */
    @ApiLog("新增或修改 獎金池投入記錄")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveBonusPoolInvestRecord")
	public R submit(@Valid @RequestBody LiveBonusPoolInvestRecord liveBonusPoolInvestRecord) {
		return R.status(liveBonusPoolInvestRecordService.saveOrUpdate(liveBonusPoolInvestRecord));
	}


	/**
	 * 删除 獎金池投入記錄
	 */
    @ApiLog("删除 獎金池投入記錄")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveBonusPoolInvestRecordService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 獎金池投入記錄
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveBonusPoolInvestRecord")
    public void export(LiveBonusPoolInvestRecord liveBonusPoolInvestRecord, HttpServletResponse response) {
        List<LiveBonusPoolInvestRecordExcelVo> list = liveBonusPoolInvestRecordService.exportLiveBonusPoolInvestRecord(liveBonusPoolInvestRecord);
        ExcelUtil.export(response, "獎金池投入記錄" + DateUtil.time(), "獎金池投入記錄", list, LiveBonusPoolInvestRecordExcelVo.class);
    }

}
