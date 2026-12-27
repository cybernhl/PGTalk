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

import org.springblade.im.activity.entity.ConcertRefundRule;
import org.springblade.im.activity.vo.ConcertRefundRuleVO;
import org.springblade.im.excel.ConcertRefundRuleExcelVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import java.util.List;

/**
 * 演唱會退票規則 Mapper 接口
 *
 * @author BladeX
 * @since 2022-03-23
 */
public interface ConcertRefundRuleMapper extends BaseMapper<ConcertRefundRule> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param concertRefundRule
	 * @return
	 */
	List<ConcertRefundRuleVO> selectConcertRefundRulePage(IPage page, ConcertRefundRuleVO concertRefundRule);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<ConcertRefundRuleExcelVo> exportConcertRefundRule(@Param(Constants.WRAPPER) Wrapper<ConcertRefundRule> wrapper);

}
