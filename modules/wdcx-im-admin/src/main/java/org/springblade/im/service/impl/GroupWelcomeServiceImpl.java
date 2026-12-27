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

import org.springblade.im.group.entity.GroupWelcome;
import org.springblade.im.group.vo.GroupWelcomeVO;
import org.springblade.im.mapper.GroupWelcomeMapper;
import org.springblade.im.service.IGroupWelcomeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 群组欢迎语设置 服务实现类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Service
public class GroupWelcomeServiceImpl extends ServiceImpl<GroupWelcomeMapper, GroupWelcome> implements IGroupWelcomeService {

	@Override
	public IPage<GroupWelcomeVO> selectGroupWelcomePage(IPage<GroupWelcomeVO> page, GroupWelcomeVO groupWelcome) {
		return page.setRecords(baseMapper.selectGroupWelcomePage(page, groupWelcome));
	}

}
