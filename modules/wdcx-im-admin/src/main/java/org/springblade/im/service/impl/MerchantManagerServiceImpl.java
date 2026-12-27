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
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.mapper.MerchantManagerMapper;
import org.springblade.im.service.IMerchantManagerService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.third.vo.MerchantManagerVO;
import org.springframework.stereotype.Service;

/**
 * 商户管理 服务实现类
 *
 * @author BladeX
 * @since 2020-09-01
 */
@Service
public class MerchantManagerServiceImpl extends ServiceImpl<MerchantManagerMapper, MerchantManager> implements IMerchantManagerService {

	@Override
	public IPage<MerchantManagerVO> selectMerchantManagerPage(IPage<MerchantManagerVO> page, MerchantManagerVO merchantManager) {
		return page.setRecords(baseMapper.selectMerchantManagerPage(page, merchantManager));
	}

}
