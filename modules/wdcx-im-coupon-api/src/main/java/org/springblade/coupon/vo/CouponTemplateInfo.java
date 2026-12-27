package org.springblade.coupon.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 優惠券模板
 *
 * @author Tyd
 * @date 2022/02/16 16:20
 */
@Data
public class CouponTemplateInfo implements Serializable {

	@ApiModelProperty(value = "模板ID")
	private String id;
	/**
	 * 券名
	 */
	@ApiModelProperty(value = "券名")
	private String name;
	/**
	 * logo
	 */
	@ApiModelProperty(value = "logo")
	private String logo;
	/**
	 * 使用說明
	 */
	@ApiModelProperty(value = "使用說明")
	private String useDesc;
	/**
	 * 注意事項
	 */
	@ApiModelProperty(value = "注意事項")
	private String attentionDesc;
	/**
	 * 優惠券分類 0 立減 1 滿減
	 */
	@ApiModelProperty(value = "優惠券分類 0 立減 1 滿減")
	private Integer category;
	/**
	 * 優惠券折扣規則
	 */
	@ApiModelProperty(value = "優惠券折扣規則", example = "base:基准,需要满多少才可以用 amount:额度,满减(20), 折扣(85), 立减(10) 格式：{ \"amount\": 1, \"base\": 10 }")
	private String discountRule;
	/**
	 * 有效期類型 1 固定日期 2 領取日開始計算
	 */
	@ApiModelProperty(value = "有效期類型 1 固定日期 2 領取日開始計算")
	private Integer periodType;
	/**
	 * 有效期規則
	 */
	@ApiModelProperty(value = "有效期規則", example = "{\"period\": 0, \"beginTime\": \"2022-02-14 09:42:27\", \"expiredTime\": \"2022-02-14 09:42:27\"}")
	private String expiration;
	/**
	 * 使用限制 0 通用 1 店家
	 */
	@ApiModelProperty(value = "使用限制 0 通用 1 店家")
	private Integer useLimit;
	/**
	 * 限制規則
	 */
	@ApiModelProperty(value = "限制規則")
	private String useRule;
	/**
	 * 優惠互斥 0 不與其他優惠共用 1 與商家優惠共用
	 */
	@ApiModelProperty(value = "優惠互斥 0 不與其他優惠共用 1 與商家優惠共用 ")
	private Integer discountExclusion;

}
