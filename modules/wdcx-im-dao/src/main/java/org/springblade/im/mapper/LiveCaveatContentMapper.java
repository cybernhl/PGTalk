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
import org.apache.ibatis.annotations.Select;
import org.springblade.im.live.entity.LiveCaveatContent;
import org.springblade.im.live.vo.LiveCaveatContentVO;

import java.util.List;

/**
 * 直播警告内容 Mapper 接口
 *
 * @author BladeX
 * @since 2021-01-30
 */
public interface LiveCaveatContentMapper extends BaseMapper<LiveCaveatContent> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveCaveatContent
	 * @return
	 */
	List<LiveCaveatContentVO> selectLiveCaveatContentPage(IPage page, LiveCaveatContentVO liveCaveatContent);

	/**
	 * 获取警告内容
	 * @param language
	 * @return
	 */
	@Select("SELECT lc.content FROM im_live_caveat AS l LEFT JOIN im_live_caveat_content AS lc ON l.id = lc.caveat_id WHERE l.`status` = 1 AND lc.`language` = #{language} order by sort")
	List<String> getLiveCaveat(String language);
}
