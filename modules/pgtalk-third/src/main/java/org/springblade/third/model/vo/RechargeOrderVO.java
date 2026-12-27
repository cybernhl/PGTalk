package org.springblade.third.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 儲值訂單
 *
 * @author Tyd
 * @date 2020/08/25 15:35
 */
@Data
public class RechargeOrderVO implements Serializable {

	private String mchId;
	private String outTradeNo;
	private String transactionId;
	private BigDecimal amount;
	private String tradeState;
	private String tradeStateDesc;
	private String attach;
	private String rechargeTime;
	private String rechargeCode;

}
