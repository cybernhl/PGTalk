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
package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.activity.model.vo.ReligiousBlessingRecordDetailVO;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.ReligiousBlessingRecord;
import org.springblade.activity.model.vo.ReligiousBlessingRecordListVO;

/**
 * 宗教祈福記錄 服务类
 *
 * @author BladeX
 * @since 2022-01-06
 */
public interface IReligiousBlessingRecordService extends IService<ReligiousBlessingRecord> {


	boolean isExistReligiousBlessingRecord(Long userId, Long templeId);

	PgPage<ReligiousBlessingRecordListVO> getReligiousBlessingRecordList(Long userId, Long templeId, PageDTO pageDTO);

	boolean updateBlessingRecordPayStatus(Long userId, String orderNo, Integer payStatus);

	Result<ReligiousBlessingRecordDetailVO> detail(Long userId, Long recordId);
}
