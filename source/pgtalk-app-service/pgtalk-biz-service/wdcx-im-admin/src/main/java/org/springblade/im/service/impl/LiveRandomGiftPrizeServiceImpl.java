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

import org.springblade.im.live.entity.LiveRandomGiftPrize;
import org.springblade.im.live.vo.LiveRandomGiftPrizeVO;
import org.springblade.im.mapper.LiveRandomGiftPrizeMapper;
import org.springblade.im.service.ILiveRandomGiftPrizeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.LiveRandomGiftPrizeExcelVo;

import java.util.List;

/**
 * 直播隨機禮物奖品 服务实现类
 *
 * @author BladeX
 * @since 2022-11-07
 */
@Service
public class LiveRandomGiftPrizeServiceImpl extends ServiceImpl<LiveRandomGiftPrizeMapper, LiveRandomGiftPrize> implements ILiveRandomGiftPrizeService {

	@Override
	public IPage<LiveRandomGiftPrizeVO> selectLiveRandomGiftPrizePage(IPage<LiveRandomGiftPrizeVO> page, LiveRandomGiftPrizeVO liveRandomGiftPrize) {
		return page.setRecords(baseMapper.selectLiveRandomGiftPrizePage(page, liveRandomGiftPrize));
	}

    @Override
    public List<LiveRandomGiftPrizeExcelVo> exportLiveRandomGiftPrize(LiveRandomGiftPrize liveRandomGiftPrize) {
        return baseMapper.exportLiveRandomGiftPrize(Condition.getQueryWrapper(liveRandomGiftPrize));
    }

}
