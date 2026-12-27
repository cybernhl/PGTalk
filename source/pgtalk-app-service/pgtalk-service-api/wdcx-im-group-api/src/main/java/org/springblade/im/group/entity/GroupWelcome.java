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
package org.springblade.im.group.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群组欢迎语设置实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@TableName("im_group_welcome")
@ApiModel(value = "GroupWelcome对象", description = "群组欢迎语设置")
public class GroupWelcome implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	* 欢迎语模版内容
	*/
		@ApiModelProperty(value = "欢迎语模版内容")
		private String weclome;
	/**
	* 排序 从小到大升序
	*/
		@ApiModelProperty(value = "排序 从小到大升序")
		private Integer sort;
	/**
	* 是否启用
	*/
		@ApiModelProperty(value = "是否启用")
		private Integer isused;


}
