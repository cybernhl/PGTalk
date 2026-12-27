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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.activity.entity.ReligiousBlessingOrder;
import org.springblade.im.activity.vo.ReligiousBlessingOrderVO;
import org.springblade.im.excel.ReligiousBlessingOrderExcelVo;
import org.springblade.im.mapper.ReligiousBlessingOrderMapper;
import org.springblade.im.service.IReligiousBlessingOrderService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 宗教祈福訂單 服务实现类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Service
public class ReligiousBlessingOrderServiceImpl extends ServiceImpl<ReligiousBlessingOrderMapper, ReligiousBlessingOrder> implements IReligiousBlessingOrderService {

	@Override
	public IPage<ReligiousBlessingOrderVO> selectReligiousBlessingOrderPage(IPage<ReligiousBlessingOrderVO> page, Map<String, Object> religiousBlessingOrder) {
		return page.setRecords(baseMapper.selectReligiousBlessingOrderPage(page,
			Condition.getQueryWrapper(religiousBlessingOrder, ReligiousBlessingOrderVO.class).lambda().orderByDesc(ReligiousBlessingOrderVO::getCreateTime)));
	}

    @Override
    public List<ReligiousBlessingOrderExcelVo> exportReligiousBlessingOrder(ReligiousBlessingOrder religiousBlessingOrder) {
        return baseMapper.exportReligiousBlessingOrder(Condition.getQueryWrapper(religiousBlessingOrder));
    }
}
