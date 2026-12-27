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

import org.springblade.im.activity.entity.ReligiousBlessingConfig;
import org.springblade.im.activity.vo.ReligiousBlessingConfigVO;
import org.springblade.im.mapper.ReligiousBlessingConfigMapper;
import org.springblade.im.service.IReligiousBlessingConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.ReligiousBlessingConfigExcelVo;

import java.util.List;

/**
 * 宗教祈福配置 服务实现类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Service
public class ReligiousBlessingConfigServiceImpl extends ServiceImpl<ReligiousBlessingConfigMapper, ReligiousBlessingConfig> implements IReligiousBlessingConfigService {

	@Override
	public IPage<ReligiousBlessingConfigVO> selectReligiousBlessingConfigPage(IPage<ReligiousBlessingConfigVO> page, ReligiousBlessingConfigVO religiousBlessingConfig) {
		return page.setRecords(baseMapper.selectReligiousBlessingConfigPage(page, religiousBlessingConfig));
	}

    @Override
    public List<ReligiousBlessingConfigExcelVo> exportReligiousBlessingConfig(ReligiousBlessingConfig religiousBlessingConfig) {
        return baseMapper.exportReligiousBlessingConfig(Condition.getQueryWrapper(religiousBlessingConfig));
    }
}
