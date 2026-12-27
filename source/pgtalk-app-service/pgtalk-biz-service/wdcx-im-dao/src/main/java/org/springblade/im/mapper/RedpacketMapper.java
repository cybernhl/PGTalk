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
import org.springblade.im.finance.entity.Redpacket;
import org.springblade.im.finance.vo.RedpacketVO;

import java.util.List;
import java.util.Map;

/**
 * 红包记录 Mapper 接口
 *
 * @author BladeX
 * @since 2020-07-09
 */
public interface RedpacketMapper extends BaseMapper<Redpacket> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param redpacket
	 * @return
	 */
	List<RedpacketVO> selectRedpacketPage(IPage page, RedpacketVO redpacket);

	Map<String,Object> selectRedpacket(@Param("redPacketId") Long redPacketId);

	List<Map<String,Object>> selectGroupRedPacket(@Param("groupId") Long groupId, Page<Map<String, Object>> mapPage);

	List<Map<String,Object>> selectCommonRedpacket(@Param("userId") long userId,@Param("whereDestId") long whereDestId,@Param("whereUserId") long whereUserId, @Param("destType")int destType);

	List<Redpacket> selectRedpacketList(@Param("status") Integer status,@Param("sendTime") Long sendTime);

}
