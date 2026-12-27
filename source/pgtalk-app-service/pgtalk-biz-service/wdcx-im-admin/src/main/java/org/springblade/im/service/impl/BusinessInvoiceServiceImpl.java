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

import org.springblade.im.user.entity.BusinessInvoice;
import org.springblade.im.user.vo.BusinessInvoiceVO;
import org.springblade.im.mapper.BusinessInvoiceMapper;
import org.springblade.im.service.IBusinessInvoiceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.BusinessInvoiceExcelVo;

import java.util.List;

/**
 * 商家發票信息 服务实现类
 *
 * @author BladeX
 * @since 2022-03-31
 */
@Service
public class BusinessInvoiceServiceImpl extends ServiceImpl<BusinessInvoiceMapper, BusinessInvoice> implements IBusinessInvoiceService {

	@Override
	public IPage<BusinessInvoiceVO> selectBusinessInvoicePage(IPage<BusinessInvoiceVO> page, BusinessInvoiceVO businessInvoice) {
		return page.setRecords(baseMapper.selectBusinessInvoicePage(page, businessInvoice));
	}

    @Override
    public List<BusinessInvoiceExcelVo> exportBusinessInvoice(BusinessInvoice businessInvoice) {
        return baseMapper.exportBusinessInvoice(Condition.getQueryWrapper(businessInvoice));
    }

	@Override
	public BusinessInvoice getBusinessInvoice(Long userId) {
		return this.lambdaQuery().eq(BusinessInvoice::getUserId, userId).last("Limit 1").one();
	}
}
