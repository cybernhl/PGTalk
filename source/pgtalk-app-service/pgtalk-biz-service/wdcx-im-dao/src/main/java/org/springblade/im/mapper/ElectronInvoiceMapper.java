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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import feign.Param;
import org.springblade.im.finance.entity.ElectronInvoice;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.vo.ElectronInvoiceVO;

import java.util.List;

/**
 * 電子發票信息記錄 Mapper 接口
 *
 * @author lgq
 * @since 2020-12-24
 */
public interface ElectronInvoiceMapper extends BaseMapper<ElectronInvoice> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param electronInvoice
	 * @return
	 */
	List<ElectronInvoiceVO> selectElectronInvoicePage(IPage page, ElectronInvoiceVO electronInvoice);

}
