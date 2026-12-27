package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 消費贈送活動條件 實體類
 *
 */
@Data
@TableName("im_consumer_presentation_activity_condition")
@ApiModel(value = "ConsumerPresentationActivityCondition对象", description = "消費贈送活動條件")
public class ConsumerPresentationActivityCondition {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活动Id
	 */
	@ApiModelProperty(value = "活动Id")
	private Long activityId;
	/**
	 * 贈送方式
	 */
	@ApiModelProperty(value = "贈送方式 0:PGP  1:PT")
	private Integer giftType;
	/**
	 * 贈送類型
	 *
	 */
	@ApiModelProperty(value = "贈送類型  0：固定贈送  1：按消費比例贈送 ")
	private Integer presentationType;
	/**
	 * 最低購點额度（區間最低）
	 */
	@ApiModelProperty(value = "最低購點额度")
	private BigDecimal purchaseLimit;
	/**
	 * 最高消費額度（區間最高）
	 */
	@ApiModelProperty(value = " 最高消費額度")
	private BigDecimal purchaseMax;
	/**
	 * 贈送金額
	 */
	@ApiModelProperty(value = "贈送金額")
	private BigDecimal giftAmount;
	/**
	 * 最高贈送金額
	 */
	@ApiModelProperty(value = "最高贈送金額")
	private BigDecimal giftAmountMax;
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
	 * 分級
	 */
	@ApiModelProperty(value = "分級")
	private Integer gradeType;
}
