package org.springblade.creditcard.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 信用卡回调
 *
 * @author Tyd
 * @date 2021/09/22 10:37
 */
@Data
@Accessors(chain = true)
public class CreditCardCallbackVO implements Serializable {

	private String cardNumber;

	private String transactionId;

	private String orderNo;

	private BigDecimal amount;

	private String authCode;

	private String callbackMessage;

	private String payTime;
}
