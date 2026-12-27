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
import org.springblade.im.finance.entity.BusinessPtActivity;
import org.springblade.im.finance.vo.BusinessPtActivityVO;
import org.springblade.im.mapper.BusinessPtActivityMapper;
import org.springblade.im.service.IBusinessPtActivityService;
import org.springframework.stereotype.Service;

/**
 * PT活动 服务实现类
 *
 * @author BladeX
 * @since 2021-09-02
 */
@Service
public class BusinessPtActivityServiceImpl extends ServiceImpl<BusinessPtActivityMapper, BusinessPtActivity> implements IBusinessPtActivityService {

	@Override
	public IPage<BusinessPtActivityVO> selectBusinessPtActivityPage(IPage<BusinessPtActivityVO> page, BusinessPtActivityVO businessPtActivity) {
		return page.setRecords(baseMapper.selectBusinessPtActivityPage(page, businessPtActivity));
	}
}
