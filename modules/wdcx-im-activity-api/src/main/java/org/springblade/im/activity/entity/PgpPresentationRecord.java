package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 滿贈PGP活動記錄實體類
 */
@Data
@TableName("im_pgp_presentation_record")
@ApiModel(value = "PgpPresentationRecord对象", description = "滿贈PGP活動記錄")
public class PgpPresentationRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 關聯活動ID
	 */
	@ApiModelProperty(value = "關聯活動ID")
	private Long activityId;
	/**
	 * 活動類型 0：首次  1：滿額贈送
	 */
	@ApiModelProperty(value = "活動類型 0：首次  1：滿額贈送")
	private Integer activityType;
	/**
	 * 贈送方式
	 */
	@ApiModelProperty(value = "贈送方式 0:PGP  1:PT 2:鑽石")
	private Integer giftType;
	/**
	 * 購點金額
	 */
	@ApiModelProperty(value = "購點金額")
	private BigDecimal purchaseAmount;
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
	 * 儲值方式 0 線上儲值 1 線下儲值
	 */
	@ApiModelProperty(value = "儲值類型 0 線上儲值 1 線下儲值")
	private Integer rechargeMode;
}
