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
package org.springblade.im.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户短信记录实体类
 *
 * @author BladeX
 * @since 2021-07-03
 */
@Data
@TableName("im_user_sms_record")
@ApiModel(value = "UserSmsRecord对象", description = "用户短信记录")
public class UserSmsRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	* 主键
	*/
		@ApiModelProperty(value = "主键")
		private Long id;
	/**
	* 区号
	*/
		@ApiModelProperty(value = "区号")
		private String nationalCode;
	/**
	* 手机号
	*/
		@ApiModelProperty(value = "手机号")
		private String phone;
	/**
	* 内容
	*/
		@ApiModelProperty(value = "内容")
		private String content;
	/**
	* 短信类型 0 普通短信 1 语音短信
	*/
		@ApiModelProperty(value = "短信类型 0 普通短信 1 语音短信")
		private Integer smsType;
	/**
	* 业务类型
	*/
		@ApiModelProperty(value = "业务类型 ")
		private Integer bizType;
	/**
	* 创建时间
	*/
		@ApiModelProperty(value = "创建时间")
		private LocalDateTime createTime;


}
