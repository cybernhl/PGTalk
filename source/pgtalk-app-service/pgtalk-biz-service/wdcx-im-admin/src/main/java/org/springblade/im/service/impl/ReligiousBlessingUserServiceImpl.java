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

import org.springblade.im.activity.entity.ReligiousBlessingUser;
import org.springblade.im.activity.vo.ReligiousBlessingUserVO;
import org.springblade.im.mapper.ReligiousBlessingUserMapper;
import org.springblade.im.service.IReligiousBlessingUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.ReligiousBlessingUserExcelVo;

import java.util.List;

/**
 * 宗教祈福用戶 服务实现类
 *
 * @author BladeX
 * @since 2022-01-10
 */
@Service
public class ReligiousBlessingUserServiceImpl extends ServiceImpl<ReligiousBlessingUserMapper, ReligiousBlessingUser> implements IReligiousBlessingUserService {

	@Override
	public IPage<ReligiousBlessingUserVO> selectReligiousBlessingUserPage(IPage<ReligiousBlessingUserVO> page, ReligiousBlessingUserVO religiousBlessingUser) {
		return page.setRecords(baseMapper.selectReligiousBlessingUserPage(page, religiousBlessingUser));
	}

    @Override
    public List<ReligiousBlessingUserExcelVo> exportReligiousBlessingUser(ReligiousBlessingUser religiousBlessingUser) {
        return baseMapper.exportReligiousBlessingUser(Condition.getQueryWrapper(religiousBlessingUser));
    }
}
