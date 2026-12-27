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

import org.joda.time.DateTime;
import org.springblade.im.operation.entity.Advert;
import org.springblade.im.operation.vo.AdvertVO;
import org.springblade.im.mapper.AdvertMapper;
import org.springblade.im.service.IAdvertService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 公告管理 服务实现类
 *
 * @author BladeX
 * @since 2020-06-03
 */
@Service
public class AdvertServiceImpl extends ServiceImpl<AdvertMapper, Advert> implements IAdvertService {

	@Override
	public IPage<AdvertVO> selectAdvertPage(IPage<AdvertVO> page, AdvertVO advert) {
		return page.setRecords(baseMapper.selectAdvertPage(page, advert));
	}

	@Override
	public void handlingExpiredAdvert() {
		Date nowTime = new Date();
		List<Advert> advertList = baseMapper.selectExpiredAdvertList(nowTime);
		advertList.parallelStream().forEach(item ->{
			item.setPublishFlag(0);
			item.setUpdateTime(nowTime);
			updateById(item);
		});

	}
}
