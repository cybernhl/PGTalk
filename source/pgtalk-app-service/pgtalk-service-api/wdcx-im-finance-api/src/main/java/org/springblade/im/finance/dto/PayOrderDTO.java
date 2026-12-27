package org.springblade.im.finance.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * PG支付DTO
 *
 * @author Tyd
 * @date 2020/08/21 10:42
 */
@Data
public class PayOrderDTO implements Serializable {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("商户订单号")
    private String outTradeNo;

    @ApiModelProperty("商户号")
    private String mchId;

    @ApiModelProperty("支付密码")
    private String payPwd;

	@ApiModelProperty("使用pt 默認值 0")
	private Integer usePt = 0;

	@ApiModelProperty("優惠券ID")
	private String couponId;
}
