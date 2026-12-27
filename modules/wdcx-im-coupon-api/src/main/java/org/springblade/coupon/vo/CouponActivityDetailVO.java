package org.springblade.coupon.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 優惠券活動列表
 *
 * @author Tyd
 * @date 2022/02/17 16:38
 */
@Data
public class CouponActivityDetailVO implements Serializable {

	@ApiModelProperty(value = "主鍵")
	private Long id;

	@ApiModelProperty(value = "活動名")
	private String name;

	@ApiModelProperty(value = "優惠券分類")
	private Integer couponCategory;

	@ApiModelProperty(value = "封面")
	private String cover;

	@ApiModelProperty(value = "庫存")
	private Integer stock;

	@ApiModelProperty(value = "是否不限數量 0 限制數量 1 不限數量")
	private Integer unlimited;

	@ApiModelProperty(value = "領取限制")
	private Integer giveLimit;

	@ApiModelProperty(value = "已領取數量")
	private Integer giveNum;

	@ApiModelProperty(value = "領取狀態 0 可領取 1 已領取 2 已領完")
	private Integer giveStatus;

	@ApiModelProperty(value = "開始時間")
	private LocalDateTime beginTime;

	@ApiModelProperty(value = "結束時間")
	private LocalDateTime endTime;

	@ApiModelProperty(value = "活動說明")
	private String activityDesc;
}
