package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.third.model.enums.AppType;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * PG支付DTO
 *
 * @author Tyd
 * @date 2020/08/21 10:42
 */
@Data
public class PgPayOrderDTO implements Serializable {

    @ApiModelProperty("商户号")
    private String mchId;

    @ApiModelProperty("商品描述")
    private String description;

    @ApiModelProperty("商户订单号")
    private String outTradeNo;

    @ApiModelProperty("交易类型 APP WEB QRCODE")
    private String tradeType = AppType.APP.getValue();

    @ApiModelProperty("交易结束时间")
    private String expireTime;

    @ApiModelProperty("附加数据")
    private String attach;

    @ApiModelProperty("通知地址")
    private String notifyUrl;

	@ApiModelProperty("重定向地址")
	private String redirectUrl;

    @ApiModelProperty("订单金额")
    private BigDecimal amount;

    @ApiModelProperty("手续费")
    private BigDecimal payFee;

    @ApiModelProperty("总金额")
    private BigDecimal total;

	@ApiModelProperty("使用優惠金額")
	private BigDecimal useDiscountMoney;

	@ApiModelProperty("付款碼")
	private String paymentCode;
}
