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
import org.springblade.im.operation.entity.IndexQuickFeatures;
import org.springblade.operation.model.vo.AppQuickFeaturesVO;
import org.springblade.operation.model.dto.AppQuickFeaturesDTO;

import java.util.List;

/**
 * 首頁快捷功能 服务类
 *
 * @author BladeX
 * @since 2021-12-20
 */
public interface IIndexQuickFeaturesService extends IService<IndexQuickFeatures> {

	List<AppQuickFeaturesVO> getIndexQuickFeaturesList();

	List<AppQuickFeaturesDTO> getIndexQuickFeaturesCategoryList();
}
