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
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ConcertOrderDTO;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.vo.ConcertOrderVO;
import org.springblade.im.config.QrcodeConfig;
import org.springblade.im.excel.ConcertOrderExcelVo;
import org.springblade.im.finance.vo.LineRechargeRecordVO;
import org.springblade.im.service.IConcertOrderService;
import org.springblade.im.util.QrCodeUtils;
import org.springframework.web.bind.annotation.*;
import org.yaml.snakeyaml.util.UriEncoder;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 演唱會訂單 控制器
 *
 * @author BladeX
 * @since 2022-02-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/concertorder")
@Api(value = "演唱會訂單", tags = "演唱會訂單接口")
@Slf4j
public class ConcertOrderController extends BladeController {

	private final IConcertOrderService concertOrderService;


	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入訂單id")
	public R<ConcertOrder> detail(@RequestParam("id")String id) {
		ConcertOrder detail = concertOrderService.detail(id);
		return R.data(detail);
	}

	/**
	 * 分页 演唱會訂單
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入concertOrder")
	public R<IPage<ConcertOrderVO>> list(ConcertOrderDTO concertOrder, Query query) {
		IPage<ConcertOrderVO> pages = concertOrderService.selectConcertOrderPage(Condition.getPage(query),concertOrder);
		return R.data(pages);
	}

	/**
	 * 自定义分页 演唱會訂單
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入concertOrder")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "payTimege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "payTimele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "用戶id", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "ticketType_equal", value = "門票類型", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "status_equal", value = "狀態", paramType = "query", dataType = "int"),
	})
	public R<IPage<ConcertOrder>> page(@RequestParam Map<String, Object>concertOrder, Query query) {
		IPage<ConcertOrder> pages = concertOrderService.page(Condition.getPage(query), Condition.getQueryWrapper(concertOrder, ConcertOrder.class).lambda().orderByDesc(ConcertOrder::getPayTime));
		return R.data(pages);
	}

	/**
	 * 新增 演唱會訂單
	 */
    @ApiLog("新增 演唱會訂單")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入concertOrder")
	public R save(@Valid @RequestBody ConcertOrder concertOrder) {
		return R.status(concertOrderService.save(concertOrder));
	}

	/**
	 * 修改 演唱會訂單
	 */
    @ApiLog("修改 演唱會訂單")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入concertOrder")
	public R update(@Valid @RequestBody ConcertOrder concertOrder) {
		return R.status(concertOrderService.updateById(concertOrder));
	}

	/**
	 * 新增或修改 演唱會訂單
	 */
    @ApiLog("新增或修改 演唱會訂單")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入concertOrder")
	public R submit(@Valid @RequestBody ConcertOrder concertOrder) {
		return R.status(concertOrderService.saveOrUpdate(concertOrder));
	}


	/**
	 * 删除 演唱會訂單
	 */
    @ApiLog("删除 演唱會訂單")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(concertOrderService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 演唱會訂單
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入concertOrder")
    public void export(ConcertOrder concertOrder, HttpServletResponse response) {
        List<ConcertOrderExcelVo> list = concertOrderService.exportConcertOrder(concertOrder);
        ExcelUtil.export(response, "演唱會訂單" + DateUtil.time(), "演唱會訂單", list, ConcertOrderExcelVo.class);
    }

	@GetMapping("/getQrcode")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "获取二维码", notes = "传入訂單id")
	public R getQrcode(@RequestParam("id")String id) {
		ConcertOrderVO detail = concertOrderService.detail(id);
		Integer payStatus = detail.getPayStatus();
		if (payStatus.equals(1)){
			String data = "concertwicket://" + detail.getId();
			log.info("url: {}", data);
			String qrCode = QrCodeUtils.creatQrCode(data, 300, 300);
			return R.data(qrCode);
		}
		return R.data(null);
	}

	/**
	 * 審批，審批成功或失敗
	 */
	@ApiLog("演唱會身心障礙優惠票審核")
	@PostMapping("/edit")
	@ApiOperationSupport(order =11)
	@ApiOperation(value = "審核", notes = "传入 concertOrderVO")
	public R edit(@RequestBody ConcertOrderVO concertOrderVO) {
		return concertOrderService.edit(concertOrderVO);
	}
}
