package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 消費贈送活動記錄 實體類
 *
 */
@Data
@TableName("im_consumer_presentation_record")
@ApiModel(value = "ConsumerPresentationRecord对象", description = "消費贈送活動記錄")
public class ConsumerPresentationRecord {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 對方id
	 */
	@ApiModelProperty(value = "對方id")
	private Long destId;
	/**
	 * 關聯活動ID
	 */
	@ApiModelProperty(value = "關聯活動ID")
	private Long activityId;
	/**
	 * 活動類型 0：不限定次數（每次）  1：限定次數
	 */
	@ApiModelProperty(value = "活動類型")
	private Integer activityType;
	/**
	 * 贈送方式
	 */
	@ApiModelProperty(value = "贈送方式 0:PGP  1:PT")
	private Integer giftType;
	/**
	 * 消費金額
	 */
	@ApiModelProperty(value = "消費金額")
	private BigDecimal consumerAmount;
	/**
	 * 贈送數額
	 */
	@ApiModelProperty(value = "贈送數額")
	private BigDecimal giftAmount;
	/**
	 * 分級
	 */
	@ApiModelProperty(value = "分級")
	private Integer gradeType;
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
	 * 公司承担金额
	 */
	@ApiModelProperty(value = "公司承担金额")
	private BigDecimal companyBearMoney;
	/**
	 * 商家承担金额
	 */
	@ApiModelProperty(value = "商家承担金额")
	private BigDecimal merchantBearMoney;
	/**
	 * 限定消費次數
	 */
	@ApiModelProperty(value = "限定消費次數")
	private Integer count;
}
