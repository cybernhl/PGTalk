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
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.LiveRandomGiftExcelVo;
import org.springblade.im.live.dto.LiveRandomGiftDTO;
import org.springblade.im.live.entity.LiveRandomGift;
import org.springblade.im.live.entity.LiveRandomGiftPrize;
import org.springblade.im.live.vo.LiveRandomGiftVO;
import org.springblade.im.mapper.LiveRandomGiftMapper;
import org.springblade.im.service.ILiveRandomGiftPrizeService;
import org.springblade.im.service.ILiveRandomGiftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 直播隨機禮物 服务实现类
 *
 * @author BladeX
 * @since 2022-11-07
 */
@Service
public class LiveRandomGiftServiceImpl extends ServiceImpl<LiveRandomGiftMapper, LiveRandomGift> implements ILiveRandomGiftService {

	@Autowired
	private ILiveRandomGiftPrizeService liveRandomGiftPrizeService;


	@Override
	public LiveRandomGiftVO detail(LiveRandomGift liveRandomGift) {
		LiveRandomGift detail = getOne(Condition.getQueryWrapper(liveRandomGift));
		LiveRandomGiftVO liveRandomGiftVO = new LiveRandomGiftVO();
		BeanUtil.copyProperties(detail, liveRandomGiftVO);
		List<LiveRandomGiftPrize> liveRandomGiftPrizes = liveRandomGiftPrizeService.lambdaQuery().eq(LiveRandomGiftPrize::getGiftId, liveRandomGift.getId()).list();
		liveRandomGiftVO.setLiveRandomGiftPrizeList(liveRandomGiftPrizes);
		return liveRandomGiftVO;
	}

	@Override
	public IPage<LiveRandomGiftVO> selectLiveRandomGiftPage(IPage<LiveRandomGiftVO> page, LiveRandomGiftVO liveRandomGift) {
		return page.setRecords(baseMapper.selectLiveRandomGiftPage(page, liveRandomGift));
	}

    @Override
    public List<LiveRandomGiftExcelVo> exportLiveRandomGift(LiveRandomGift liveRandomGift) {
        return baseMapper.exportLiveRandomGift(Condition.getQueryWrapper(liveRandomGift));
    }

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean submitLiveRandomGift(LiveRandomGiftDTO liveRandomGiftDTO) {
		List<LiveRandomGiftPrize> liveRandomGiftPrizeList = liveRandomGiftDTO.getLiveRandomGiftPrizeList();
		if (Func.isEmpty(liveRandomGiftPrizeList) || liveRandomGiftPrizeList.size() == 0) {
			return false;
		}
		boolean save = this.saveOrUpdate(liveRandomGiftDTO);
		if (!save) {
			return false;
		}
		return liveRandomGiftPrizeService.saveOrUpdateBatch(liveRandomGiftPrizeList.stream().peek(item -> item.setGiftId(liveRandomGiftDTO.getId())).collect(Collectors.toList()));
	}
}
