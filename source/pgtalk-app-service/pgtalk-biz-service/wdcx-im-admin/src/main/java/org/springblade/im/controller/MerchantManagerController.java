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
import org.apache.commons.lang.StringUtils;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.AesUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.service.IMerchantManagerService;
import org.springblade.im.third.cache.ThirdManagerCache;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.vo.MerchantManagerVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 商户管理 控制器
 *
 * @author BladeX
 * @since 2020-09-01
 */
@RestController
@AllArgsConstructor
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
@RequestMapping("/imAdmin/merchantmanager")
@Api(value = "商户管理", tags = "商户管理接口")
public class MerchantManagerController extends BladeController {

	private final IMerchantManagerService merchantManagerService;

	private StringRedisTemplate stringRedisTemplate;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入merchantManager")
	public R<MerchantManager> detail(MerchantManager merchantManager) {
		MerchantManager detail = merchantManagerService.getOne(Condition.getQueryWrapper(merchantManager));
		return R.data(detail);
	}

	/**
	 * 分页 商户管理
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入merchantManager")
	public R<IPage<MerchantManager>> list(MerchantManager merchantManager, Query query) {
		IPage<MerchantManager> pages = merchantManagerService.page(Condition.getPage(query), Condition.getQueryWrapper(merchantManager));
		return R.data(pages);
	}

	/**
	 * 自定义分页 商户管理
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入merchantManager")
	public R<IPage<MerchantManagerVO>> page(MerchantManagerVO merchantManager, Query query) {
		IPage<MerchantManagerVO> pages = merchantManagerService.selectMerchantManagerPage(Condition.getPage(query), merchantManager);
		return R.data(pages);
	}

	/**
	 * 新增 商户管理
	 */
	@ApiLog("生成商户秘钥")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "生成商户秘钥", notes = "传入userId,name")
	public R save(@Valid @RequestBody MerchantManager merchantManager) {
		String dataKey = AesUtil.genAesKey();
		String secretKey = AesUtil.genAesKey();
		String appId = StringUtils.substring(AesUtil.genAesKey(), 14);
		merchantManager.setMchId(appId.toUpperCase());
		merchantManager.setSecretKey(secretKey.toUpperCase());
		merchantManager.setDataKey(dataKey.toUpperCase());
		stringRedisTemplate.opsForHash().put("ApplicationDomain", appId, merchantManager.getDomain());
		return R.status(merchantManagerService.save(merchantManager));
	}

	/**
	 * 修改 商户管理
	 */
	@ApiLog("修改 商户管理")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入merchantManager")
	public R update(@Valid @RequestBody MerchantManager merchantManager) {
		return R.status(merchantManagerService.updateById(merchantManager));
	}

	/**
	 * 新增或修改 商户管理
	 */
	@ApiLog("新增或修改 商户管理")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入merchantManager")
	public R submit(@Valid @RequestBody MerchantManager merchantManager) {
		stringRedisTemplate.opsForHash().put("ApplicationDomain", merchantManager.getMchId(), merchantManager.getDomain());
		ThirdManagerCache.cleanCacheMerchant(merchantManager.getMchId());
		return R.status(merchantManagerService.saveOrUpdate(merchantManager));
	}


	/**
	 * 删除 商户管理
	 */
	@ApiLog("删除 商户管理")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(merchantManagerService.removeByIds(Func.toLongList(ids)));
	}


}

