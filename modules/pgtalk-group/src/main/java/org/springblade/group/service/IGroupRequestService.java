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
package org.springblade.group.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.group.entity.GroupRequest;
import org.springblade.im.group.vo.GroupRequestVO;

import java.util.List;

/**
 * 群組邀請記錄 服务类
 *
 * @author BladeX
 * @since 2022-10-26
 */
public interface IGroupRequestService extends IService<GroupRequest> {


	boolean deleteGroupRequest(Long groupId, Long friendId);

	List<Long> getGroupRequestList(Long groupId, Long userId, List<Long> friendIds);

	PgPage<GroupRequestVO> getGroupRequestPage(Long userId, Long groupId, String keyword, PageDTO pageDTO);

	boolean withdrawGroupRequest(Long groupId, Long userId, Long friendId);

	boolean deleteUserGroupRequest(Long userId, Long friendId);

	boolean deleteUserGroupRequest(Long userId);
}
