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
import org.springblade.coupon.dto.CouponTemplateDTO;
import org.springblade.coupon.entity.CouponTemplate;
import org.springblade.coupon.vo.CouponTemplateVO;
import org.springblade.im.excel.CouponTemplateExcelVo;

import java.util.List;

/**
 * 優惠券模板 服务类
 *
 * @author BladeX
 * @since 2022-02-16
 */
public interface ICouponTemplateService extends IService<CouponTemplate> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param couponTemplate
	 * @return
	 */
	IPage<CouponTemplateVO> selectCouponTemplatePage(IPage<CouponTemplateVO> page, CouponTemplateVO couponTemplate);

    /**
     * 导出
     *
     * @param couponTemplate
     * @return
     */
    List<CouponTemplateExcelVo> exportCouponTemplate(CouponTemplate couponTemplate);

	R saveCouponTemplate (CouponTemplateDTO templateDTO);

	R handlingExpiredCouponTemplate();
}
