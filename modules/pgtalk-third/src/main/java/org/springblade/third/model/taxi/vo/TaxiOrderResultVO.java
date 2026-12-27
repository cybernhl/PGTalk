package org.springblade.third.model.taxi.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 訂車結果
 *
 * @author Tyd
 * @date 2021/12/08 15:09
 */
@NoArgsConstructor
@Data
public class TaxiOrderResultVO extends TaxiResultVO implements Serializable {


	/**
	 * Jobs : [{"OrderId":"362be9c5688b49e4a5e017978c3c25eb","JobId":"DIP21011100004"}]
	 * ExtInfo : null
	 */
	private List<Jobs> Jobs;

	@NoArgsConstructor
	@Data
	public static class Jobs implements Serializable {
		/**
		 * OrderId : 362be9c5688b49e4a5e017978c3c25eb
		 * JobId : DIP21011100004
		 */

		private String OrderId;
		private String JobId;
	}
}
