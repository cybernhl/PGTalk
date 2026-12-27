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

import org.springblade.im.group.entity.GroupMemberStatistics;
import org.springblade.im.group.vo.GroupMemberStatisticsVO;
import org.springblade.im.mapper.GroupMemberStatisticsMapper;
import org.springblade.im.service.IGroupMemberStatisticsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 群组成员活跃度统计表 服务实现类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Service
public class GroupMemberStatisticsServiceImpl extends ServiceImpl<GroupMemberStatisticsMapper, GroupMemberStatistics> implements IGroupMemberStatisticsService {

	@Override
	public IPage<GroupMemberStatisticsVO> selectGroupMemberStatisticsPage(IPage<GroupMemberStatisticsVO> page, GroupMemberStatisticsVO groupMemberStatistics) {
		return page.setRecords(baseMapper.selectGroupMemberStatisticsPage(page, groupMemberStatistics));
	}

}
