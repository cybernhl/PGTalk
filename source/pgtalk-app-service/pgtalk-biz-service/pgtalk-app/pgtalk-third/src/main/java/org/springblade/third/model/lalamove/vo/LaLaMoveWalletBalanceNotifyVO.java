package org.springblade.third.model.lalamove.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 预付金通知VO
 *
 * @author Tyd
 * @date 2021/09/17 10:15
 */
@NoArgsConstructor
@Data
public class LaLaMoveWalletBalanceNotifyVO implements Serializable {

	private String currency;
	private String amount;
	private String updatedAt;
}
