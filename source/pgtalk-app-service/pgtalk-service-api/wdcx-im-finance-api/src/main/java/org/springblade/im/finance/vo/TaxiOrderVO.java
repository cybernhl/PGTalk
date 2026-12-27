package org.springblade.im.finance.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单VO
 *
 * @author Tyd
 * @date 2020/08/28 15:46
 */
@Data
public class TaxiOrderVO implements Serializable {

    private String outTradeNo;

    private String name;
    @ApiModelProperty("实际支付金额")
    private String total;
    @ApiModelProperty("订单金额")
    private String payment;
    @ApiModelProperty("折扣金额")
    private String discount;

    private String description;

	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
}
