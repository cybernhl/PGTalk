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

import org.springblade.im.activity.entity.GameActivityPrize;
import org.springblade.im.activity.vo.GameActivityPrizeVO;
import org.springblade.im.mapper.GameActivityPrizeMapper;
import org.springblade.im.service.IGameActivityPrizeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.GameActivityPrizeExcelVo;

import java.util.List;

/**
 * 遊戲活动奖品 服务实现类
 *
 * @author BladeX
 * @since 2022-11-01
 */
@Service
public class GameActivityPrizeServiceImpl extends ServiceImpl<GameActivityPrizeMapper, GameActivityPrize> implements IGameActivityPrizeService {

	@Override
	public IPage<GameActivityPrizeVO> selectGameActivityPrizePage(IPage<GameActivityPrizeVO> page, GameActivityPrizeVO gameActivityPrize) {
		return page.setRecords(baseMapper.selectGameActivityPrizePage(page, gameActivityPrize));
	}

    @Override
    public List<GameActivityPrizeExcelVo> exportGameActivityPrize(GameActivityPrize gameActivityPrize) {
        return baseMapper.exportGameActivityPrize(Condition.getQueryWrapper(gameActivityPrize));
    }
}
