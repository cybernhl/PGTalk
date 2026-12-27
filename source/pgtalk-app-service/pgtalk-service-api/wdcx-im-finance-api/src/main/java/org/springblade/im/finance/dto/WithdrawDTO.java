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
package org.springblade.im.finance.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.finance.entity.Withdraw;

/**
 * 提现记录数据传输对象实体类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WithdrawDTO extends Withdraw {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("昵称")
	private String nickName;

	@ApiModelProperty("申请开始时间")
	private Long applyStartTime;

	@ApiModelProperty("申请结束时间")
	private Long applyEndTime;

	@ApiModelProperty("完成开始时间")
	private Long completeStartTime;

	@ApiModelProperty("完成结束时间")
	private Long completeEndTime;
}
