package org.springblade.third.model.lalamove.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * LalaMove报价
 *
 * @author Tyd
 * @date 2021/09/16 16:05
 */
@NoArgsConstructor
@Data
public class LalaMoveQuotationVO implements Serializable {


	/**
	 * orderRef : 121710908136
	 * totalFee : 120
	 * totalFeeCurrency : NTD
	 */

	private String orderRef;
	private String totalFee;
	private String totalFeeCurrency;
}
