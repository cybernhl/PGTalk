package org.springblade.im.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商家分類表实体类
 *
 */
@Data
@TableName(value = "im_business_category", autoResultMap = true)
@ApiModel(value = "BusinessCategory对象", description = "商家分類表")
public class BusinessCategory implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 分類名稱
	 */
	@ApiModelProperty(value = "分類名稱")
	private String cateName;

	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;

	/**
	 * 狀態 0 正常 1 刪除
	 */
	@ApiModelProperty(value = "狀態 0 正常 1 刪除")
	private Integer isDeleted;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;
}
