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

import org.springblade.im.activity.dto.ConcertActivityDTO;
import org.springblade.im.activity.dto.ConcertRefundRuleDTO;
import org.springblade.im.activity.entity.ConcertRefundRule;
import org.springblade.im.activity.vo.ConcertRefundRuleVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.ConcertRefundRuleExcelVo;
import org.springblade.im.model.dto.ConcertRefundDTO;

import java.util.List;

/**
 * 演唱會退票規則 服务类
 *
 * @author BladeX
 * @since 2022-03-23
 */
public interface IConcertRefundRuleService extends IService<ConcertRefundRule> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param concertRefundRule
	 * @return
	 */
	IPage<ConcertRefundRuleVO> selectConcertRefundRulePage(IPage<ConcertRefundRuleVO> page, ConcertRefundRuleVO concertRefundRule);

    /**
     * 导出
     *
     * @param concertRefundRule
     * @return
     */
    List<ConcertRefundRuleExcelVo> exportConcertRefundRule(ConcertRefundRule concertRefundRule);

    boolean saveConcertRefundRule(ConcertRefundDTO concertRefundDTO);

    boolean updateConcertRefundRule(ConcertRefundDTO concertRefundDTO);

	boolean submitConcertTicket(ConcertRefundDTO concertRefundDTO);

	ConcertRefundDTO detailConcertRefundRule(Long activityId);
}
