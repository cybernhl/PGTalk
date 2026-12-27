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

import org.springblade.im.third.entity.GameRechargeRecord;
import org.springblade.im.third.vo.GameRechargeRecordVO;
import org.springblade.im.mapper.GameRechargeRecordMapper;
import org.springblade.im.service.IGameRechargeRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 第三方充值记录 服务实现类
 *
 * @author BladeX
 * @since 2021-04-14
 */
@Service
public class GameRechargeRecordServiceImpl extends ServiceImpl<GameRechargeRecordMapper, GameRechargeRecord> implements IGameRechargeRecordService {

	@Override
	public IPage<GameRechargeRecordVO> selectGameRechargeRecordPage(IPage<GameRechargeRecordVO> page, GameRechargeRecordVO gameRechargeRecord) {
		return page.setRecords(baseMapper.selectGameRechargeRecordPage(page, gameRechargeRecord));
	}

}
