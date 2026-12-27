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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.mapper.BroadcastMessageMapper;
import org.springblade.im.operation.entity.BroadcastMessage;
import org.springblade.im.operation.vo.BroadcastMessageVO;
import org.springblade.im.push.feign.IPushClient;
import org.springblade.im.service.IBroadcastMessageService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 广播消息管理 服务实现类
 *
 * @author BladeX
 * @since 2021-03-31
 */
@Service
@AllArgsConstructor
public class BroadcastMessageServiceImpl extends ServiceImpl<BroadcastMessageMapper, BroadcastMessage> implements IBroadcastMessageService {

	private DtpExecutor asyncTaskExecutor;

	private IPushClient pushClient;

	@Override
	public IPage<BroadcastMessageVO> selectBroadcastMessagePage(IPage<BroadcastMessageVO> page, BroadcastMessageVO broadcastMessage) {
		return page.setRecords(baseMapper.selectBroadcastMessagePage(page, broadcastMessage));
	}

	/**
	 * 编辑
	 * @param broadcastMessage
	 * @return
	 */
	@Override
	public R submit(BroadcastMessage broadcastMessage) {
		if (broadcastMessage.getId() != null) {
			BroadcastMessage message = this.getById(broadcastMessage.getId());
			if (message.getPublishFlag() == 1) {
				return R.fail("消息已发布无法修改");
			}
		}
		// 即刻发送
		Date now = DateUtil.now();
		if (broadcastMessage.getSendType() == 0) {
			broadcastMessage.setPublishFlag(1);
			broadcastMessage.setPublishTime(now);
			broadcastMessage.setStatus(1);
			sendBroadcastMessage(broadcastMessage);
		}
		// 定时发送
		if (broadcastMessage.getSendType() == 1) {
			broadcastMessage.setPublishFlag(0);
			broadcastMessage.setStatus(0);
		}
		return R.status(this.saveOrUpdate(broadcastMessage));
	}

	@Override
	public R sendAppointmentMessage() {
		Date now = DateUtil.now();
		List<BroadcastMessage> list = this.lambdaQuery()
			.eq(BroadcastMessage::getPublishFlag, 0)
			.eq(BroadcastMessage::getSendType, 1)
			.eq(BroadcastMessage::getStatus, 0)
			.le(BroadcastMessage::getSendTime, now)
			.list();
		list.stream().forEach(item -> {
			sendBroadcastMessage(item);
			item.setStatus(1);
			item.setPublishFlag(1);
			item.setPublishTime(now);
			updateById(item);
		});
		return R.success("发送成功");
	}

	/**
	 * 发送广播消息
	 * @param broadcastMessage
	 */
	private void sendBroadcastMessage(BroadcastMessage broadcastMessage) {
		asyncTaskExecutor.execute(() -> {
			Map<String, String> params = Maps.newHashMap();
			params.put("title", broadcastMessage.getTitle());
			params.put("body", broadcastMessage.getContent());
			pushClient.sendBroadcastNotification(params);
		});
	}
}
