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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.vo.ConcertRefundOrderVO;
import org.springblade.im.group.entity.GroupMember;
import org.springblade.im.group.vo.GroupMemberVO;
import org.springblade.im.mapper.GroupMemberMapper;
import org.springblade.im.service.IGroupMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 群组成员 服务实现类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Slf4j
@Service
public class GroupMemberServiceImpl extends ServiceImpl<GroupMemberMapper, GroupMember> implements IGroupMemberService {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Override
	public IPage<GroupMemberVO> selectGroupMemberPage(IPage<GroupMemberVO> page, GroupMemberVO groupMember) {
		QueryWrapper<GroupMemberVO> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq(groupMember.getGroupId() !=null,"g.groupId",groupMember.getGroupId());
		return page.setRecords(baseMapper.selectGroupMemberPage(page, queryWrapper));
	}

	@Override
	public void refreshGroupMemberCache(Long userId, Integer isOfficialStar) {

		StopWatch stopWatch = new StopWatch("刷新群用户官方账号标识");

		stopWatch.start("查询群组信息");
		List<GroupMember> list = this.lambdaQuery().eq(GroupMember::getUserId, userId).list();
		List<String> keys = new ArrayList<>();
		String prefix = "GroupMemberCache:";
		for (GroupMember groupMember : list) {
			keys.add(prefix + groupMember.getGroupId());
		}
		stopWatch.stop();

		stopWatch.start("查询群组缓存信息");
		List<Object> groupMemberCacheList = bladeStringRedis.getRedisTemplate().executePipelined((RedisCallback<String>) connection -> {
			StringRedisConnection conn = (StringRedisConnection) connection;
			for (String key : keys) {
				conn.hGet(key, userId.toString());
			}
			return null;
		});
		stopWatch.stop();

		stopWatch.start("刷新群组缓存");
		bladeStringRedis.getRedisTemplate().executePipelined((RedisCallback<String>) connection -> {
			StringRedisConnection conn = (StringRedisConnection) connection;
			int size = groupMemberCacheList.size();
			for (int i = 0; i < size; i++) {
				String key = keys.get(i);
				Object groupMember = groupMemberCacheList.get(i);
				if (Func.isEmpty(groupMember)) {
					continue;
				}
				Map map = JSONObject.parseObject(groupMember.toString(), Map.class);
				map.put("isOfficialStar", isOfficialStar);
				conn.hSet(key, userId.toString(), Func.toJson(map));
			}
			return null;
		});
		stopWatch.stop();
		log.info(stopWatch.prettyPrint());
	}


}
