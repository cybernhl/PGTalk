package org.springblade.coupon.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 優惠券規則
 *
 * @author Tyd
 * @date 2022/02/18 15:03
 */
@Data
public class CouponRule implements Serializable {

	@ApiModelProperty(value = "優惠券折扣規則", example = "base:基准,需要满多少才可以用 amount:额度,满减(20), 折扣(85), 立减(10) 格式：{ \"amount\": 1, \"base\": 10 }")
	private String discountRule;

	@ApiModelProperty(value = "有效期類型 1 固定日期 2 領取日開始計算")
	private Integer periodType;

	@ApiModelProperty(value = "有效期規則", example = "{\"period\": 0, \"beginTime\": \"2022-02-14 09:42:27\", \"expiredTime\": \"2022-02-14 09:42:27\"}")
	private String expiration;

	@ApiModelProperty(value = "使用限制 0 通用 1 店家")
	private Integer useLimit;

	@ApiModelProperty(value = "限制規則")
	private String useRule;

	@ApiModelProperty(value = "優惠互斥 0 不與其他優惠共用 1 與商家優惠共用 ")
	private Integer discountExclusion;

}
