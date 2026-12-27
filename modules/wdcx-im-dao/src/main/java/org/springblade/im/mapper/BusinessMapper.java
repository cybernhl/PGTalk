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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.excel.BusinessAgentExcelVO;
import org.springblade.im.excel.BusinessExcelVo;
import org.springblade.im.user.dto.BusinessAgentDTO;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.vo.BusinessAgentVO;
import org.springblade.im.user.vo.BusinessDetailVO;
import org.springblade.im.user.vo.BusinessVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 商家表 Mapper 接口
 *
 * @author Tyd
 * @since 2020-03-16
 */
public interface BusinessMapper extends BaseMapper<Business> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<BusinessVO> selectBusinessPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<BusinessVO> wrapper);

	/**
	 * 根据用户id查询商家
	 * @param userId
	 * @return
	 */
	BusinessVO selectBusinessByUserId(@Param("userId") Long userId);

	/**
	 * 導出
	 *
	 * @param wrapper
	 * @return
	 */
	List<BusinessExcelVo> exportBusiness(@Param(Constants.WRAPPER) Wrapper<BusinessVO> wrapper);

	Map<String, Object> businessDetail(@Param("userId") Long userId);

	List<Map<String, Object>> findNearbyBusinesses(Double latitude, Double longitude, @Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<Business> wrapper);

	List<Map<String, Object>> selectBusiness(@Param("name") String name, @Param("memberIds") Set<String> memberIds, Page<Map<String, Object>> businessPage);

	List<Business> selectAgentBusinessUserList(@Param("agentId") Long agentId, @Param("userId") Long userId, @Param("nickName") String nickName);

	List<BusinessAgentVO> selectBusinessAgentUserList(IPage<BusinessAgentVO> page, @Param(Constants.WRAPPER) Wrapper<BusinessAgentDTO> wrapper);

	List<BusinessAgentExcelVO> exportAgentBusinessList(@Param(Constants.WRAPPER) Wrapper<BusinessAgentDTO> wrapper);

	List<Map<String, Object>> selectBusinessList(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<Business> wrapper);

	List<BusinessDetailVO> getIndexBusinessList(@Param("latitude") Double latitude, @Param("longitude") Double longitude, @Param("participant") String participant, @Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<Business> wrapper);
}
