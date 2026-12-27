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
public class UserCouponDetailVO extends UserCouponListVO implements Serializable {

	@ApiModelProperty(value = "可使用時間")
	private LocalDateTime beginTime;

	@ApiModelProperty(value = "券碼")
	private String couponCode;

	@ApiModelProperty(value = "使用說明")
	private String useDesc;

	@ApiModelProperty(value = "注意事項")
	private String attentionDesc;

}
