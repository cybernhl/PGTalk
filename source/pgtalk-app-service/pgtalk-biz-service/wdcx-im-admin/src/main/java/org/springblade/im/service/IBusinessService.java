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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.tool.api.R;
import org.springblade.im.common.CheckoutType;
import org.springblade.im.finance.dto.BusinessAgentUpdateDTO;
import org.springblade.im.excel.BusinessAgentExcelVO;
import org.springblade.im.excel.BusinessExcelVo;
import org.springblade.im.model.excel.BusinessImportExcelVo;
import org.springblade.im.user.dto.BusinessAgentDTO;
import org.springblade.im.user.dto.BusinessDTO;
import org.springblade.im.user.dto.BusinessSearchDTO;
import org.springblade.im.user.dto.LoginDTO;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.vo.AppUserInfo;
import org.springblade.im.user.vo.BusinessAgentVO;
import org.springblade.im.user.vo.BusinessVO;

import java.util.List;

/**
 * 商家表 服务类
 *
 * @author Tyd
 * @since 2020-03-16
 */
public interface IBusinessService extends IService<Business> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param business
	 * @return
	 */
	IPage<BusinessVO> selectBusinessPage(IPage<BusinessVO> page, BusinessSearchDTO business);

	/**
	 * 新增商家
	 * @param business
	 * @return
	 */
	R saveBusiness(BusinessDTO business);

	/**
	 * 商家详情
	 * @param id
	 * @return
	 */
	BusinessVO detail(Long id);

	/**
	 * 转为商家
	 * @param business
	 * @return
	 */
	R toBusiness(BusinessDTO business);

	/**
	 * 導出店家
	 * @param businessDTO
	 * @return
	 */
	List<BusinessExcelVo> exportBusiness(BusinessSearchDTO businessDTO);

	/**
	 * 编辑商家
	 * @param business
	 * @return
	 */
	R updateBusiness(BusinessDTO business);

	/**
	 * 获取启用商家
	 * @param checkoutPeriod
	 * @param checkoutType
	 * @return
	 */
	List<Business> getEnableBusinessList(Integer checkoutPeriod, Integer checkoutType);

	/**
	 * 根据用户查询商家
	 * @param userId
	 * @return
	 */
	Business selectBusinessByUserId(Long userId);

	/**
	 * 登录
	 *
	 * @param loginDTO
	 * @return
	 */
	R<AppUserInfo> login(LoginDTO loginDTO);

	/**
	 * 初始化
	 */
	void initMerchantRole();

    R importBusiness(List<BusinessImportExcelVo> excelVos);

	boolean cleanBusinessAgent(Long anentId);

	boolean updateBusinessAgent(Long anentId);

	Business getByUserId(Long userId);

	List<Long> getAgentBusinessList(Long agentId, CheckoutType checkoutType);

	List<Business> getAgentBusinessUserList(Long agentId, Long userId, String nickName);

	IPage<BusinessAgentVO> getAgentBusinessList(IPage<BusinessAgentVO> page, BusinessAgentDTO businessAgentDTO);

	List<BusinessAgentExcelVO> exportAgentBusinessList(BusinessAgentDTO businessAgentDTO);

	boolean updateBusinessAgent(BusinessAgentUpdateDTO updateDTO);
}
