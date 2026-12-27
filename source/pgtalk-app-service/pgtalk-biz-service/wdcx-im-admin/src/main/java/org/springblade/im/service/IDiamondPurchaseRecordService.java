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
import org.springblade.im.excel.DiamondPurchaseRecordExcelVo;
import org.springblade.im.finance.dto.DiamondPurchaseRecordDTO;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.vo.DiamondPurchaseRecordVO;

import java.util.List;

/**
 * 购买钻石记录 服务类
 *
 * @author BladeX
 * @since 2021-06-22
 */
public interface IDiamondPurchaseRecordService extends IService<DiamondPurchaseRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param diamondPurchaseRecord
	 * @return
	 */
	IPage<DiamondPurchaseRecordVO> selectDiamondPurchaseRecordPage(IPage<DiamondPurchaseRecordVO> page, DiamondPurchaseRecordDTO diamondPurchaseRecord) throws Exception;

	/**
	 * 鑽石購買記錄
	 * @param diamondPurchaseRecordDTO
	 * @return
	 */
    List<DiamondPurchaseRecordExcelVo> exportDiamondPurchaseRecord(DiamondPurchaseRecordDTO diamondPurchaseRecordDTO) throws Exception;

	R reviewOrder(DiamondPurchaseRecord diamondPurchaseRecord);
}
