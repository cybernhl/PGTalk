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
package org.springblade.user.controller;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.Result;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.im.user.vo.IssuanceCategoryVO;
import org.springblade.system.cache.DictCache;
import org.springblade.system.entity.Dict;
import org.springblade.user.model.vo.IssuanceCode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 控制器
 *
 * @author BladeX
 * @since 2021-07-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/issuance")
@Api(value = "", tags = "证件接口")
public class IssuanceController extends BladeController {

	/**
	 * 获取发证编码
	 */
	@GetMapping("/codeList")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "获取发证编码", notes = "传入issuanceCode")
	public Result<List<IssuanceCode>> codeList() {
		List<Dict> issuanceCodeList = DictCache.getList("issuance_code");
		List<IssuanceCode> list = new ArrayList<>();
		for (Dict dict: issuanceCodeList) {
			IssuanceCode code = new IssuanceCode();
			code.setCode(dict.getDictKey());
			code.setPlace(dict.getDictValue());
			list.add(code);
		}
		return Result.data(list);
	}

	/**
	 * 获取发证类别
	 */
	@GetMapping("/categoryList")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "获取发证类别")
	public Result<List<IssuanceCategoryVO>> categoryList() {
		List<IssuanceCategoryVO> list = new ArrayList<>();
		List<Dict> categoryList = DictCache.getList("issuance_category_list");
		for (Dict dict : categoryList) {
			int value = Integer.parseInt(dict.getDictKey());
			String name = dict.getDictValue();
			IssuanceCategoryVO vo = IssuanceCategoryVO.builder()
				.name(name)
				.value(value).build();
			list.add(vo);

		}
		return Result.data(list);
	}
}
