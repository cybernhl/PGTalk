package org.springblade.im.finance.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单VO
 *
 * @author Tyd
 * @date 2020/08/28 15:46
 */
@Data
public class PgPayOrderVO implements Serializable {

	@ApiModelProperty(value = "第三方訂單號")
    private String outTradeNo;

	@ApiModelProperty(value = "商家名")
    private String name;

	@ApiModelProperty(value = "產品描述")
    private String description;

	@ApiModelProperty(value = "商家id")
	private Long businessId;

	@ApiModelProperty("实际支付金额")
	private String total;

	@ApiModelProperty("重定向地址")
	private String redirectUrl;

	@ApiModelProperty("交易类型 APP WEB QRCODE MICROPAY")
	private String tradeType;

	@ApiModelProperty(value = "商戶ID")
	private String appId;

	@ApiModelProperty(value = "自動使用優惠折扣 0 否 1 是")
	private Integer autoUseDiscount;

	@ApiModelProperty(value = "參與優惠金額")
	private BigDecimal useDiscountMoney;
}
