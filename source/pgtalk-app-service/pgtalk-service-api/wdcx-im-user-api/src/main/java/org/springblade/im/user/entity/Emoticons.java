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

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表情实体类
 *
 * @author BladeX
 * @since 2021-09-10
 */
@Data
@TableName("im_emoticons")
@ApiModel(value = "Emoticons对象", description = " 表情")
public class Emoticons implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;
	/**
	 * 表情名稱
	 */
	@ApiModelProperty(value = "表情名稱")
	@TableField(condition = SqlCondition.LIKE)
	private String emoticonsName;
	/**
	 * 縮略圖
	 */
	@ApiModelProperty(value = "縮略圖")
	private String imageUrl;
	/**
	 * 搜尋Tags
	 */
	@ApiModelProperty(value = "搜尋Tags")
	private String tag;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 狀態 0：禁用  1：启用
	 */
	@ApiModelProperty(value = "狀態 0：禁用  1：启用")
	private Integer status;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 修改時間
	 */
	@ApiModelProperty(value = "修改時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;
	/**
	 * 修改人
	 */
	@ApiModelProperty(value = "修改人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;


}
