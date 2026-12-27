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
package org.springblade.im.wrapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.BusinessExtendData;
import org.springblade.im.user.vo.BusinessVO;
import org.springblade.system.cache.DictCache;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 商家表包装类,返回视图层所需的字段
 *
 * @author Tyd
 * @since 2020-03-16
 */
public class BusinessWrapper extends BaseEntityWrapper<Business, BusinessVO>  {

	public static BusinessWrapper build() {
		return new BusinessWrapper();
 	}

	@Override
	public BusinessVO entityVO(Business business) {
		BusinessVO businessVO = Objects.requireNonNull(BeanUtil.copy(business, BusinessVO.class));
		return businessVO;
	}

	public BusinessVO entityVOv2(BusinessVO businessVO) {
		Integer status = businessVO.getStatus();
		if (Func.isNotEmpty(status)) {
			businessVO.setStatusStr(DictCache.getValue("business_status", status));
		}
		String extendDataStr = businessVO.getExtendDataStr();
		if (Func.isNotBlank(extendDataStr)) {
			businessVO.setExtendData(JSONObject.parseObject(extendDataStr, BusinessExtendData.class));
			businessVO.setExtendDataStr(null);
		}

		return businessVO;
	}

	public List<BusinessVO> listVOv2(List<BusinessVO> list) {
		return list.stream().map(this::entityVOv2).collect(Collectors.toList());
	}

	public IPage<BusinessVO> pageVOv2(IPage<BusinessVO> pages) {
		List<BusinessVO> records = listVOv2(pages.getRecords());
		IPage<BusinessVO> pageVo = new Page(pages.getCurrent(), pages.getSize(), pages.getTotal());
		pageVo.setRecords(records);
		return pageVo;
	}
}
