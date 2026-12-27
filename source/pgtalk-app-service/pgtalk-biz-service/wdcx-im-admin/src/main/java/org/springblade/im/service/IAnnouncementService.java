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

import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.operation.vo.AnnouncementVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 公告管理 服务类
 *
 * @author BladeX
 * @since 2020-04-12
 */
public interface IAnnouncementService extends IService<Announcement> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param announcement
	 * @return
	 */
	IPage<AnnouncementVO> selectAnnouncementPage(IPage<AnnouncementVO> page, AnnouncementVO announcement);

	List<Announcement> getAnnouncementList(Integer publishFlag, Integer sendType,Integer status);

}
