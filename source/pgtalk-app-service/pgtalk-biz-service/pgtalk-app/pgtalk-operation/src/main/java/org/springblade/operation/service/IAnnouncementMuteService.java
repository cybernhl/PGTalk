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
package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.operation.entity.AnnouncementMute;

/**
 * 公告勿擾 服务类
 *
 * @author BladeX
 * @since 2021-12-01
 */
public interface IAnnouncementMuteService extends IService<AnnouncementMute> {


	/**
	 * 獲取公告通知狀態
	 * @param userId
	 * @param announcementType
	 * @return
	 */
	Result getAnnouncementNoticeStatus(Long userId, int announcementType);

	/**
	 * 設置公告通知狀態
	 * @param userId
	 * @param announcementType
	 * @param mute
	 * @return
	 */
	Result updateAnnouncementNoticeStatus(Long userId, int announcementType, int mute);
}
