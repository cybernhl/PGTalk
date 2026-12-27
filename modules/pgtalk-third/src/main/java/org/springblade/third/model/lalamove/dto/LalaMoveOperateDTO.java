package org.springblade.third.model.lalamove.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.Min;
import java.io.Serializable;

/**
 * lalamove操作
 *
 * @author Tyd
 * @date 2021/09/16 14:59
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class LalaMoveOperateDTO implements Serializable {

	@ApiModelProperty(value = "订单号")
	private Long orderId;

	@Min(10)
	@ApiModelProperty(value = "小费")
	private Integer tips;

	@ApiModelProperty(value = "支付密码")
	private String payPwd;

	@ApiModelProperty("使用pt")
	private Integer usePt;

	@ApiModelProperty("优惠券ID")
	private String couponId;
}
