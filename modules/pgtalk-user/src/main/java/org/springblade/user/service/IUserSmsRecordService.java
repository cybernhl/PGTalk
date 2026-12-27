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
package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.user.entity.UserSmsRecord;

/**
 * 用户短信记录 服务类
 *
 * @author BladeX
 * @since 2021-07-03
 */
public interface IUserSmsRecordService extends IService<UserSmsRecord> {


	void saveSmsRecord(String nationalCode, String phone, String content, Integer smsType, Integer bizType);
}
