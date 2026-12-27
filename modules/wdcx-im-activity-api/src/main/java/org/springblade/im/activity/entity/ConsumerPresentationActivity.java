package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 消費贈送活動實體類
 *
 */
@Data
@TableName("im_consumer_presentation_activity")
@ApiModel(value = "ConsumerPresentationActivity对象", description = "消費贈送活動")
public class ConsumerPresentationActivity {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活动名称
	 */
	@ApiModelProperty(value = "活动名称")
	private String activityName;
	/**
	 * 活动介绍
	 */
	@ApiModelProperty(value = "活动介绍")
	private String activityDesc;
	/**
	 * 消費贈送方式：0：單次  1：限制次數
	 */
	@ApiModelProperty(value = "消費贈送方式")
	private Integer consumptionGiftType;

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
	 * 参与店家
	 */
	@ApiModelProperty(value = "参与店家")
	private String participant;
	/**
	 * 贈送金額公司占比
	 */
	@ApiModelProperty(value = "贈送金額公司占比")
	private Integer companyProportion;
	/**
	 * 店家占比
	 */
	@ApiModelProperty(value = "贈送金額店家占比")
	private Integer businessProportion;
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
	 * 次數限定
	 */
	@ApiModelProperty(value = "次數限定")
	private Integer count;
}
