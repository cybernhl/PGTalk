package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 第三方活动支出
 *
 * @author Tyd
 * @date 2020/08/13 16:32
 */
@Data
public class ThirdTransactionDTO implements Serializable {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("PGP点数")
    private BigDecimal amount;

    @ApiModelProperty("交易属性 1 加点 -1 扣点")
    private Integer tradeType;

    @ApiModelProperty("交易订单号")
    private String transactionId;

    @ApiModelProperty("附加数据")
    private String attach;

	@ApiModelProperty("钱包类型 0 普通账户 1 商家账户")
	private Integer walletType;

    @ApiModelProperty("交易描述")
    private String description;

    @ApiModelProperty("商户ID")
    private String mchId;

    @ApiModelProperty("凭证")
    private String accessToken;
}
