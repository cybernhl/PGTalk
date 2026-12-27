package org.springblade.coupon.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.coupon.entity.CouponTemplate;
import org.springblade.coupon.vo.CouponTemplateInfo;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
public class SettlementInfo {

    @ApiModelProperty("用戶ID")
    private Long userId;

	@ApiModelProperty("優惠券ID")
	private String couponId;

	@ApiModelProperty("關聯")
	private String associate;

	@ApiModelProperty("訂單金額")
	private BigDecimal orderMoney;

	@ApiModelProperty("業務類型")
	private Integer bizType;

	@ApiModelProperty("優惠券信息")
	private CouponTemplate couponTemplateInfo;

}
