package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * PG充值DTO
 *
 * @author Tyd
 * @date 2020/08/21 10:42
 */
@Data
public class PgRechargeOrderDTO implements Serializable {

    @ApiModelProperty("商户号")
    private String mchId;

    @ApiModelProperty("商户订单号")
    private String outTradeNo;

    @ApiModelProperty("附加数据")
    private String attach;

	@ApiModelProperty("儲值碼")
	private String rechargeCode;
}
