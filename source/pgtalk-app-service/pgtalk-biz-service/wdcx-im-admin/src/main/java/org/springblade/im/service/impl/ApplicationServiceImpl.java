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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.tool.api.R;
import org.springblade.im.mapper.ApplicationMapper;
import org.springblade.im.service.IApplicationService;
import org.springblade.im.third.entity.Application;
import org.springblade.im.third.vo.ApplicationVO;
import org.springframework.stereotype.Service;

import static org.springblade.core.cache.constant.CacheConstant.PARAM_CACHE;

/**
 * 应用管理 服务实现类
 *
 * @author BladeX
 * @since 2020-12-25
 */
@Service
public class ApplicationServiceImpl extends ServiceImpl<ApplicationMapper, Application> implements IApplicationService {

	@Override
	public IPage<ApplicationVO> selectApplicationPage(IPage<ApplicationVO> page, ApplicationVO application) {
		return page.setRecords(baseMapper.selectApplicationPage(page, application));
	}

	@Override
	public R applicationEnableList() {
		return R.data(baseMapper.selectApplicationEnable());
	}

	@Override
	public R updateApplicationEnable(String key, String value) {
		baseMapper.updateApplicationEnable(key, value);
		CacheUtil.clear(PARAM_CACHE);
		CacheUtil.clear(PARAM_CACHE, Boolean.FALSE);
		return R.success("成功");
	}
}
