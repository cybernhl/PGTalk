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
package org.springblade.im.finance.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.finance.entity.ConsumerTransferRecord;

/**
 * 消费转账记录视图实体类
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "ConsumerTransferRecordVO对象", description = "消费转账记录")
public class ConsumerTransferRecordVO extends ConsumerTransferRecord {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("昵称")
	private String nickName;

}
