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

import org.springblade.im.third.entity.DeliveryTips;
import org.springblade.im.third.vo.DeliveryTipsVO;
import org.springblade.im.excel.DeliveryTipsExcelVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import java.util.List;

/**
 * 外送小费 Mapper 接口
 *
 * @author BladeX
 * @since 2021-09-23
 */
public interface DeliveryTipsMapper extends BaseMapper<DeliveryTips> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param deliveryTips
	 * @return
	 */
	List<DeliveryTipsVO> selectDeliveryTipsPage(IPage page, DeliveryTipsVO deliveryTips);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<DeliveryTipsExcelVo> exportDeliveryTips(@Param(Constants.WRAPPER) Wrapper<DeliveryTips> wrapper);

}
