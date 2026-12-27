package org.springblade.third.model.lalamove.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 下单
 *
 * @author Tyd
 * @date 2021/09/16 14:59
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class LalaMoveOrderDTO extends LalaMoveQuotationsDTO implements Serializable {


	/**
	 * quotedTotalFee : {"amount":"120","currency":"NTD"}
	 */

	private QuotedTotalFee quotedTotalFee;
	private boolean pod = false;
	private boolean sms = false;

	@NoArgsConstructor
	@Data
	public static class QuotedTotalFee implements Serializable {
		/**
		 * amount : 120
		 * currency : NTD
		 */

		private String amount;
		private String currency;
	}
}
