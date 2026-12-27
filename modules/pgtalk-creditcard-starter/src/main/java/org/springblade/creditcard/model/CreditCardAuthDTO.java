package org.springblade.creditcard.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 信用卡授权
 *
 * @author Tyd
 * @date 2021/08/16 15:50
 */
@Data
@Accessors(chain = true)
public class CreditCardAuthDTO implements Serializable {

	private String transactionId;
	private String cardNo;
	private String expireDate;
	private String securityCode;
	private BigDecimal amount;
	private String userIp;
	private String approveCode;
	private String remark;
	private Integer orderType;
	private Integer appType;
}
