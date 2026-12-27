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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springblade.im.live.entity.VoiceChatPayTemplate;
import org.springblade.im.mapper.VoiceChatPayTemplateMapper;
import org.springblade.im.service.IVoiceChatPayTemplateService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.live.vo.VoiceChatPayTemplateVO;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 收费列表 服务实现类
 *
 * @author BladeX
 * @since 2021-03-26
 */
@Service
public class VoiceChatPayTemplateServiceImpl extends ServiceImpl<VoiceChatPayTemplateMapper, VoiceChatPayTemplate> implements IVoiceChatPayTemplateService {

	@Override
	public IPage<VoiceChatPayTemplateVO> selectVoiceChatPayTemplatePage(IPage<VoiceChatPayTemplateVO> page, VoiceChatPayTemplateVO voiceChatPayTemplate) {
		return page.setRecords(baseMapper.selectVoiceChatPayTemplatePage(page, voiceChatPayTemplate));
	}

	@Override
	public List<VoiceChatPayTemplate> getTemplateList() {
		return baseMapper.selectList(new QueryWrapper<>(new VoiceChatPayTemplate()).orderByDesc("pay_money"));
	}

}
