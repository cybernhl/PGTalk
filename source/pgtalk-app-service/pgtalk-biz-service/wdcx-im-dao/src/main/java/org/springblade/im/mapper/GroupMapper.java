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

import com.baomidou.mybatisplus.annotation.SqlParser;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.group.entity.Group;
import org.springblade.im.group.vo.GroupVO;

import java.util.List;
import java.util.Map;

/**
 * 群组 Mapper 接口
 *
 * @author BladeX
 * @since 2020-07-09
 */
public interface GroupMapper extends BaseMapper<Group> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param group
	 * @return
	 */
	List<GroupVO> selectGroupPage(IPage page, GroupVO group);

	Map<String, Object> getGroupMemberInfo(@Param("groupId") Long groupId, @Param("userId") Long userId);

	List<Map<String, Object>> getAllMemberInfo(@Param("groupId") Long groupId);

	Map<String, Object> selectGroupInfo(@Param("userId") Long userId, @Param("groupId") Long groupId);

	Map<String, Object> selectGroupAndUserInfo(@Param("userId") Long userId, @Param("groupId") Long groupId);

	List<Group> selectGroupByIdOrName(@Param("groupName") String groupName);

	List<Group> selectGroupList(@Param("createrId") Long createrId,@Param("expireEndTime") Long expireEndTime);

	Group selectOneGroupByUserId(@Param("groupId") Long groupId);

	@SqlParser(filter=true)
	List<Group> selectPublicGroup(@Param("userId")Long userId,@Param("groupName") String groupName, @Param(Constants.WRAPPER) Wrapper<Group> wrapper);
}
