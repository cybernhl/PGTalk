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

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.operation.vo.AnnouncementVO;

import java.util.List;
import java.util.Map;

/**
 * 公告管理 Mapper 接口
 *
 * @author BladeX
 * @since 2020-04-12
 */
public interface AnnouncementMapper extends BaseMapper<Announcement> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param announcement
	 * @return
	 */
	List<AnnouncementVO> selectAnnouncementPage(IPage page, AnnouncementVO announcement);

	List<Map<String, Object>> selectAnnouncementList(@Param("userId") Long userId, @Param("registerTime") String registerTime, @Param("type") Integer type, Page<Map<String, Object>> page);

	List<Map<String, Object>> selectAnnouncementNum(@Param("userId") Long userId, @Param("registerTime") String registerTime);

	List<Map<String, Object>> selectAnnouncementPopUps(@Param("userId") Long userId);

	List<Announcement> selectUnreadAnnouncement(@Param("userId") Long userId, @Param("type") Long type);

}
