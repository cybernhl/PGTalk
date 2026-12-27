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
package org.springblade.im.operation.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.operation.entity.Announcement;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * AnnouncementMessage Feign接口类
 *
 * @author Chill
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface IAnnouncementClient {

	String API_PREFIX = "/client";
	String SEND = API_PREFIX + "/do-send-msg";
	String ANNOUNCEMENT_LIST = API_PREFIX + "/announcement-list";
	String SEND_BROADCAST_MESSAGE = API_PREFIX + "/send-broadcast-message";


	/**
	 * 发送消息
	 *
	 * @return
	 * @param announcementId
	 */
	@GetMapping(SEND)
	R doSendMsg(@RequestParam Long announcementId,@RequestParam Boolean publishFlag,@RequestParam Boolean isOfficial);

	/**
	 * 发送消息
	 *
	 * @return
	 * @param publishFlag
	 */
	@GetMapping(ANNOUNCEMENT_LIST)
	List<Announcement> getAnnouncementList (@RequestParam Integer publishFlag, @RequestParam Integer sendType, @RequestParam Integer status);

	/**
	 * 发送广播消息
	 * @return
	 */
	@GetMapping(SEND_BROADCAST_MESSAGE)
	R sendBroadcastMessage();

}
