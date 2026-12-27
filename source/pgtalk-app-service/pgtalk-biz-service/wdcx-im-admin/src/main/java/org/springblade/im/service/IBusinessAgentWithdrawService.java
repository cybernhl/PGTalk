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
import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.BusinessAgentWithdraw;
import org.springblade.im.model.vo.WithdrawDetailDTO;
import org.springblade.im.finance.vo.BusinessAgentWithdrawDetailVO;
import org.springblade.im.finance.vo.BusinessAgentWithdrawVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.BusinessAgentWithdrawExcelVo;

import java.util.List;

/**
 * 商家代理商结算报表 服务类
 *
 * @author BladeX
 * @since 2021-08-26
 */
public interface IBusinessAgentWithdrawService extends IService<BusinessAgentWithdraw> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param queryWrapper
	 * @return
	 */
	IPage<BusinessAgentWithdrawVO> selectBusinessAgentWithdrawPage(IPage<BusinessAgentWithdrawVO> page, Wrapper<BusinessAgentWithdrawVO> queryWrapper);

    /**
     * 导出
     *
     * @param businessAgentWithdraw
     * @return
     */
    List<BusinessAgentWithdrawExcelVo> exportBusinessAgentWithdraw(BusinessAgentWithdrawVO businessAgentWithdraw);

	@GlobalTransactional
	R automaticBusinessSettlement(Integer checkoutPeriod, String date);

	IPage<BusinessAgentWithdrawDetailVO> selectWithdrawDetailList(IPage<Object> page, WithdrawDetailDTO withdrawDetailDTO);

	R submit(BusinessAgentWithdraw businessAgentWithdraw);
}
