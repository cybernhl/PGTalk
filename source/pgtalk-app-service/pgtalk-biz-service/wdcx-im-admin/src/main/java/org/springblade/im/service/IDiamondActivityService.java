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

import org.springblade.im.finance.dto.DiamondActivityDTO;
import org.springblade.im.finance.entity.DiamondActivity;
import org.springblade.im.finance.vo.DiamondActivityVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.DiamondActivityExcelVo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 鑽石活动 服务类
 *
 * @author BladeX
 * @since 2022-10-21
 */
public interface IDiamondActivityService extends IService<DiamondActivity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param diamondActivity
	 * @return
	 */
	IPage<DiamondActivityVO> selectDiamondActivityPage(IPage<DiamondActivityVO> page, DiamondActivityVO diamondActivity);

    /**
     * 导出
     *
     * @param diamondActivity
     * @return
     */
    List<DiamondActivityExcelVo> exportDiamondActivity(DiamondActivity diamondActivity);

	DiamondActivityVO detail(DiamondActivity diamondActivity);

	@Transactional(rollbackFor = Exception.class)
	boolean submitDiamondActivity(DiamondActivityDTO diamondActivityDTO);
}
