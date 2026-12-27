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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.group.entity.GroupMember;
import org.springblade.im.group.vo.GroupMemberVO;

import java.util.List;
import java.util.Map;

/**
 * 群组成员 Mapper 接口
 *
 * @author BladeX
 * @since 2020-07-09
 */
public interface GroupMemberMapper extends BaseMapper<GroupMember> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @return
	 */
	List<GroupMemberVO> selectGroupMemberPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<GroupMemberVO> wrapper);

	int updateGroupMemberReceiveTip(@Param("receiveTip") Integer receiveTip, @Param("userId") Long userId, @Param("groupId") Long groupId);

	Map<String, Object> selectGroupMember(@Param("groupId") Long groupId, @Param("userId") Long userId, @Param("isAccept") Integer isAccept);

	Map<String, Object> selectGroupMemberInfo(@Param("groupId") Long groupId, @Param("userId") Long userId);

	List<Map<String, Object>> selectGroupMemberInfoList(@Param("groupId") Long groupId, @Param("robotId") Long robotId);

	int updateGroupMemberField(@Param("field") String field, @Param("value") String value, @Param("groupId") Long groupId, @Param("userId") Long userId);

	List<Map<String, Object>> selectQuiteGroupLog(@Param("groupId") Long groupId, IPage<Map<String, Object>> page);

	List<Map<String, Object>> getGroupInfo(@Param("userId") Long userId);

	List<GroupMember> selectGroupId(@Param("userId") Long userId);

	List<GroupMemberVO> getGroupMemberListByUserId(@Param("userId") Long userId);

	List<GroupMemberVO> queryTransferGroupMembers(@Param("userId") Long userId, @Param("groupIds") List<Long> groupIds);
}
