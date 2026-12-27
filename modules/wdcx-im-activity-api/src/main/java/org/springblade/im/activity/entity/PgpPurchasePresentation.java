package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 購PGP贈送 實現類
 *
 * @author BladeX
 *
 */
@Data
@TableName("im_pgp_purchase_presentation")
@ApiModel(value = "PgpPurchasePresentation对象", description = "Pgp活动")
public class PgpPurchasePresentation implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活動名稱
	 */
	@ApiModelProperty(value = "活動名稱")
	private String activityName;
	/**
	 * 活動類型：0：首次購點  1：購點滿贈
	 */
	@ApiModelProperty(value = "活動類型")
	private Integer activityType;
	/**
	 * 非首次購點贈送方式：0：單次  1：纍加
	 */
	@ApiModelProperty(value = "非首次購點贈送方式")
	private Integer giftWayType;
	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	private Date startTime;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private Date endTime;
	/**
	 * 状态 1：启用 0：未启用
	 */
	@ApiModelProperty(value = "状态 1：启用 0：未启用")
	private Integer status;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;

	/**
	 * 儲值方式 0 線上儲值 1 線下儲值
	 */
	@ApiModelProperty(value = "儲值類型 0 線上儲值 1 線下儲值")
	private Integer rechargeMode;
}
