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
package org.springblade.im.mapper;

import org.springblade.im.excel.UnitBusinessAgentWithdrawExcelVo;
import org.springblade.im.finance.entity.BusinessAgentWithdrawDetail;
import org.springblade.im.finance.vo.BusinessAgentWithdrawDetailVO;
import org.springblade.im.excel.BusinessAgentWithdrawDetailExcelVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.springblade.im.user.dto.UnitBusinessAgentWithdrawDTO;
import org.springblade.im.user.vo.UnitBusinessAgentWithdrawVO;

import java.util.List;

/**
 * 商家代理商结算报表明细 Mapper 接口
 *
 * @author BladeX
 * @since 2021-08-26
 */
public interface BusinessAgentWithdrawDetailMapper extends BaseMapper<BusinessAgentWithdrawDetail> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param businessAgentWithdrawDetail
	 * @return
	 */
	List<BusinessAgentWithdrawDetailVO> selectBusinessAgentWithdrawDetailPage(IPage page, BusinessAgentWithdrawDetailVO businessAgentWithdrawDetail);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<BusinessAgentWithdrawDetailExcelVo> exportBusinessAgentWithdrawDetail(@Param(Constants.WRAPPER) Wrapper<BusinessAgentWithdrawDetailVO> wrapper);

	/**
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<UnitBusinessAgentWithdrawVO> selectBusinessWithdrawDetailList(IPage page, @Param(Constants.WRAPPER) Wrapper<UnitBusinessAgentWithdrawDTO> wrapper);

	/**
	 * 导出
	 * @param wrapper
	 * @return
	 */
	List<UnitBusinessAgentWithdrawExcelVo> exportBusinessWithdrawDetailList(@Param(Constants.WRAPPER) Wrapper<UnitBusinessAgentWithdrawDTO> wrapper);

}
