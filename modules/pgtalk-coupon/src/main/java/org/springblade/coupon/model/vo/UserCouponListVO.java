package org.springblade.coupon.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用戶優惠券
 *
 * @author Tyd
 * @date 2022/02/18 14:33
 */
@Data
public class UserCouponListVO implements Serializable {

	@ApiModelProperty(value = "優惠券ID")
	private String couponId;

	@ApiModelProperty(value = "券名")
	private String couponName;

	@ApiModelProperty(value = "過期時間")
	private LocalDateTime expireTime;

	@ApiModelProperty(value = "優惠券分類")
	private Integer couponCategory;

	@ApiModelProperty(value = "優惠券Logo")
	private String couponLogo;

	@ApiModelProperty(value = "狀態 0 未使用 1 已使用 2 已過期")
	private Integer status;

	@ApiModelProperty(value = "使用限制 0 通用 1 店家")
	private Integer useLimit;

	@ApiModelProperty(value = "限制規則")
	private String useRule;

	@ApiModelProperty(value = "優惠互斥 0 不與其他優惠共用 1 與商家優惠共用 ")
	private Integer discountExclusion;

	@ApiModelProperty(value = "優惠券折扣規則", example = "base:基准,需要满多少才可以用 amount:额度,满减(20), 折扣(85), 立减(10) 格式：{ \"amount\": 1, \"base\": 10 }")
	private String discountRule;
}
