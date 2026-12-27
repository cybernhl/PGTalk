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
package org.springblade.friend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.im.friend.entity.FriendRequest;
import org.springblade.im.friend.vo.FriendRequestVO;

import java.util.List;

/**
 * 服务类
 *
 * @author BladeX
 * @since 2021-05-14
 */
public interface FriendRequestService extends IService<FriendRequest> {

	PgPage<FriendRequestVO> getFriendRequest(Long userId, Integer pageNo);

	boolean saveOrUpdateFriendRequest(Long userId, Long friendId,  Integer applyStatus, String applyRemark);

	boolean updateFriendRequest(Long userId, Long friendId, Integer status);

	boolean deleteUserFriendRequest(Long userId);

	boolean deleteFriendRequest(Long userId, Long friendId);

	List<Long> getFriendIdList(Long userId);

    boolean deleteFriendRequest(Long userId);

	Integer getUserFriendStatus(Long userId, Long friendId);

	Integer getFriendRequestCount(Long userId);
}
