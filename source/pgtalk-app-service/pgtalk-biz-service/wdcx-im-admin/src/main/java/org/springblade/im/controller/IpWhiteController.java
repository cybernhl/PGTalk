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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.entity.IpWhite;
import org.springblade.im.service.IIpWhiteService;
import org.springblade.im.third.vo.IpWhiteVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * ip白名单 控制器
 *
 * @author BladeX
 * @since 2020-09-02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/ipwhite")
@Api(value = "ip白名单", tags = "ip白名单接口")
public class IpWhiteController extends BladeController {

	private final IIpWhiteService ipWhiteService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入ipWhite")
	public R<IpWhite> detail(IpWhite ipWhite) {
		IpWhite detail = ipWhiteService.getOne(Condition.getQueryWrapper(ipWhite));
		return R.data(detail);
	}

	/**
	 * 分页 ip白名单
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入ipWhite")
	public R<IPage<IpWhite>> list(IpWhite ipWhite, Query query) {
		IPage<IpWhite> pages = ipWhiteService.page(Condition.getPage(query), Condition.getQueryWrapper(ipWhite));
		return R.data(pages);
	}

	/**
	 * 自定义分页 ip白名单
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入ipWhite")
	public R<IPage<IpWhiteVO>> page(IpWhiteVO ipWhite, Query query) {
		IPage<IpWhiteVO> pages = ipWhiteService.selectIpWhitePage(Condition.getPage(query), ipWhite);
		return R.data(pages);
	}

	/**
	 * 新增 ip白名单
	 */
    @ApiLog("新增ip白名单")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入ipWhite")
	public R save(@Valid @RequestBody IpWhite ipWhite) {
		return R.status(ipWhiteService.save(ipWhite));
	}

	/**
	 * 修改 ip白名单
	 */
    @ApiLog("修改 ip白名单")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入ipWhite")
	public R update(@Valid @RequestBody IpWhite ipWhite) {
		return R.status(ipWhiteService.updateById(ipWhite));
	}

	/**
	 * 新增或修改 ip白名单
	 */
    @ApiLog("新增或修改ip白名单")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入ipWhite")
	public R submit(@Valid @RequestBody IpWhite ipWhite) {
		boolean saveOrUpdate = ipWhiteService.saveOrUpdate(ipWhite);
		if (saveOrUpdate) {
			ipWhiteService.refreshWhitelistCache();
		}
		return R.status(saveOrUpdate);
	}


	/**
	 * 删除 ip白名单
	 */
    @ApiLog("删除 ip白名单")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(ipWhiteService.removeByIds(Func.toLongList(ids)));
	}


}
