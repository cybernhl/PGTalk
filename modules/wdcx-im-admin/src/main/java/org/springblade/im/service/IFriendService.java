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
package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.excel.FriendExcelVo;
import org.springblade.im.friend.dto.FriendDTO;
import org.springblade.im.friend.entity.Friend;
import org.springblade.im.friend.vo.FriendVO;

import java.util.List;

/**
 * 好友列表 服务类
 *
 * @author Tyd
 * @since 2020-03-16
 */
public interface IFriendService extends IService<Friend> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param friend
	 * @return
	 */
	IPage<FriendVO> selectFriendPage(IPage<FriendVO> page, FriendDTO friend);

	/**
	 * 導出
	 * @param friendDTO
	 * @return
	 */
	List<FriendExcelVo> exportFriend(FriendDTO friendDTO);

	/**
	 * 補齊好友列表互相追蹤
	 */
	void repairFriendSubscribe();
}
