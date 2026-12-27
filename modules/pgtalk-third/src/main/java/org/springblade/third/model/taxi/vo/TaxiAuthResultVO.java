package org.springblade.third.model.taxi.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 大車隊授權
 *
 * @author Tyd
 * @date 2021/12/07 14:22
 */
@NoArgsConstructor
@Data
public class TaxiAuthResultVO extends TaxiResultVO implements Serializable {


	/**
	 * AccessToken : 070a7b4a76e8450c96a9a3284c839419
	 * Expired : 2021-12-07T16:02:24.517
	 * ExpiredUTCT : 1638864144517
	 * ServerUTCT : 1638858144529
	 */

	private String AccessToken;
	private String Expired;
	private long ExpiredUTCT;
	private long ServerUTCT;
}
