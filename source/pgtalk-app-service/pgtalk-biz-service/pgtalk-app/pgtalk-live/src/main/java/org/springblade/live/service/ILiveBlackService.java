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
package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.live.entity.LiveBlack;
import org.springblade.im.live.vo.LiveBlackVO;

import java.util.List;

/**
 * 直播黑名單 服务类
 *
 * @author BladeX
 * @since 2022-01-21
 */
public interface ILiveBlackService extends IService<LiveBlack> {
	/**
	 * 查詢出黑名單
	 *
	 * @return
	 */
	List<LiveBlackVO> getBlackList(Long userId);

	/**
	 * 添加黑名單
	 */
	boolean submit(Long userId, long anchorId );

	/**
	 * 是否是黑名單
	 */
	boolean isBlack(long userId, long anchorId);

	/**
	 * 刪除黑名單
	 */
	boolean removeBlack(Long userId, long anchorId);
}
