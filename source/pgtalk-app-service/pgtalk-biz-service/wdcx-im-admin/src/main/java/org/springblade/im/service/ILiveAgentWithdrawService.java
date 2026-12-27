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
package org.springblade.im.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.im.live.entity.LiveAgentWithdraw;
import org.springblade.im.live.vo.LiveAgentWithdrawDetailVO;
import org.springblade.im.live.vo.LiveAgentWithdrawVO;
import org.springblade.im.model.excel.LiveAgentWithdrawAdminExcelVo;
import org.springblade.im.model.excel.LiveAgentWithdrawDetailExcelVo;
import org.springblade.im.model.excel.LiveAgentWithdrawExcelVo;
import org.springblade.im.model.vo.WithdrawDetailDTO;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 直播声聊代理商提现 服务类
 *
 * @author BladeX
 * @since 2021-06-24
 */
public interface ILiveAgentWithdrawService extends IService<LiveAgentWithdraw> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param queryWrapper
	 * @return
	 */
	IPage<LiveAgentWithdrawVO> selectLiveAgentWithdrawPage(IPage<LiveAgentWithdrawVO> page, Wrapper<LiveAgentWithdraw> queryWrapper);

	R submit(LiveAgentWithdraw liveAgentWithdraw);

	IPage<LiveAgentWithdrawDetailVO> selectWithdrawDetailList(IPage<Map<String, Object>> page, Integer withdrawType, WithdrawDetailDTO withdrawDetailDTO);

	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "automaticAgentLiveSettlement", param = "#withdrawType", leaseTime = 60 * 60)
	R automaticAgentLiveSettlement(@RequestParam Integer withdrawType, @RequestParam Integer checkoutPeriod, @RequestParam String date);

    String getWithdrawScope(Integer checkoutPeriod, LocalDate now);

    List<LiveAgentWithdrawExcelVo> exportLiveAgentWithdraw(Wrapper<LiveAgentWithdraw> queryWrapper);

	List<LiveAgentWithdrawAdminExcelVo> exportLiveAgentWithdrawAdmin(Wrapper<LiveAgentWithdraw> queryWrapper);

	List<LiveAgentWithdrawDetailExcelVo> exportLiveAgentWithdrawDetail(Integer withdrawType, WithdrawDetailDTO withdrawDetailDTO);
}
