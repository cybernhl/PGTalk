package org.springblade.activity.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 支付祈福訂單
 *
 * @author Tyd
 * @date 2022/01/06 14:45
 */
@Data
public class BlessingPayOrderDTO implements Serializable {

	@ApiModelProperty(value = "寺廟ID")
	private Long templeId;

	@ApiModelProperty("支付密碼")
	private String payPwd;

	@ApiModelProperty("訂單號")
	private String orderNo;

	@ApiModelProperty("使用pt 默認值 0")
	private Integer usePt = 0;

	@ApiModelProperty("優惠券ID")
	private String couponId;

}
