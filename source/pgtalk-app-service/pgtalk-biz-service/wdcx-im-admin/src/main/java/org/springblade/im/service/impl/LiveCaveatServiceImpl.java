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
import com.google.common.collect.Lists;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.dto.LiveCaveatDTO;
import org.springblade.im.live.entity.LiveCaveat;
import org.springblade.im.live.entity.LiveCaveatContent;
import org.springblade.im.mapper.LiveCaveatMapper;
import org.springblade.im.service.ILiveCaveatContentService;
import org.springblade.im.service.ILiveCaveatService;
import org.springblade.im.live.vo.LiveCaveatVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 直播警告 服务实现类
 *
 * @author BladeX
 * @since 2021-01-30
 */
@Service
public class LiveCaveatServiceImpl extends ServiceImpl<LiveCaveatMapper, LiveCaveat> implements ILiveCaveatService {

	@Autowired
	private ILiveCaveatContentService liveCaveatContentService;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Override
	public IPage<LiveCaveatVO> selectLiveCaveatPage(IPage<LiveCaveatVO> page, LiveCaveatVO liveCaveat) {
		return page.setRecords(baseMapper.selectLiveCaveatPage(page, liveCaveat));
	}

	@Override
	public R detail(LiveCaveat liveCaveat) {
		LiveCaveat one = this.getOne(Condition.getQueryWrapper(liveCaveat));
		if (Func.isNull(one)) {
			return R.fail("不存在");
		}
		LiveCaveatVO liveCaveatVO = Objects.requireNonNull(BeanUtil.copy(one, LiveCaveatVO.class));
		liveCaveatVO.setCaveatContents(liveCaveatContentService.lambdaQuery().eq(LiveCaveatContent::getCaveatId, one.getId()).list());
		return R.data(liveCaveatVO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R submit(LiveCaveatDTO liveCaveatDTO) {
		boolean isUpdate = false;
		if (liveCaveatDTO.getId() != null) {
			isUpdate = true;
		}
		boolean update = this.saveOrUpdate(liveCaveatDTO);
		List<LiveCaveatContent> contents = liveCaveatDTO.getCaveatContents();
		if (!isUpdate) {
			for (LiveCaveatContent content : contents) {
				content.setCaveatId(liveCaveatDTO.getId());
			}
		}
		if (update) {
			refreshCache(contents);
			liveCaveatContentService.saveOrUpdateBatch(contents);
		}
		return R.status(update);
	}

	/**
	 * 刷新缓存
	 * @param contents
	 */
	private void refreshCache(List<LiveCaveatContent> contents) {
		List<String> list = Lists.newArrayList();
		list.add("LiveCaveat:zh-tc");
		for (LiveCaveatContent content : contents) {
			list.add("LiveCaveat:" + content.getLanguage());
		}
		if (list.size() > 0) {
			bladeStringRedis.del(list);
		}
	}
}
