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
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.springblade.common.constant.RedisKeyConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.ServiceAutoReplyConfigMapper;
import org.springblade.im.operation.entity.ServiceAutoReplyConfig;
import org.springblade.im.operation.vo.ServiceAutoReplyConfigVO;
import org.springblade.im.service.IServiceAutoReplyConfigService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 客服自动回复配置 服务实现类
 *
 * @author BladeX
 * @since 2020-08-20
 */
@Service
@AllArgsConstructor
public class ServiceAutoReplyConfigServiceImpl extends ServiceImpl<ServiceAutoReplyConfigMapper, ServiceAutoReplyConfig> implements IServiceAutoReplyConfigService {

	private StringRedisTemplate redisTemplate;

	@Override
	public IPage<ServiceAutoReplyConfigVO> selectServiceAutoReplyConfigPage(IPage<ServiceAutoReplyConfigVO> page, ServiceAutoReplyConfigVO serviceAutoReplyConfig) {
		return page.setRecords(baseMapper.selectServiceAutoReplyConfigPage(page, serviceAutoReplyConfig));
	}

	private List<ServiceAutoReplyConfig> getServiceAutoReplyConfigListByUserId(Long userId) {
		return this.lambdaQuery().eq(ServiceAutoReplyConfig::getUserId, userId).list();
	}

	/**
	 * 刷新自动回复配置
	 *
	 * @author Tyd
	 * @date 2020-08-20 14:51
	 */
	@Override
	public void refreshServiceAutoReplyConfig(Long userId) {
		// 删除原配置
		String serviceConfigKey = RedisKeyConstant.SERVICE_ACCOUNT_CONFIG.concat(userId.toString());
		redisTemplate.delete(serviceConfigKey);
		List<ServiceAutoReplyConfig> list = getServiceAutoReplyConfigListByUserId(userId);
		list.stream().forEach(serviceAutoReplyConfig -> {

			String[] weeks = Func.split(serviceAutoReplyConfig.getWeek(), StringPool.COMMA);

			for (String week : weeks) {

				String weekDay = DateUtils.weekDays[Integer.parseInt(week)];

				String tempKey = weekDay.concat(StringPool.AT).concat(serviceAutoReplyConfig.getStartTime()).concat(StringPool.DASH).concat(serviceAutoReplyConfig.getEndTime());

				redisTemplate.opsForHash().put(serviceConfigKey, tempKey, serviceAutoReplyConfig.getContent());
			}
		});
	}
}
