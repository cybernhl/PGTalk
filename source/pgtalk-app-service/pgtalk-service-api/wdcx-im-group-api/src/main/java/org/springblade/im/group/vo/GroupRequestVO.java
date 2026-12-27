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
package org.springblade.im.group.vo;

import io.swagger.annotations.ApiModelProperty;
import org.springblade.im.group.entity.GroupRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;

/**
 * 群組邀請記錄视图实体类
 *
 * @author BladeX
 * @since 2022-10-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "GroupRequestVO对象", description = "群組邀請記錄")
public class GroupRequestVO extends GroupRequest {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("暱稱")
	private String nickName;
	@ApiModelProperty("頭像")
	private String headUrl;
	@ApiModelProperty("備註名")
	private String remark;
}
