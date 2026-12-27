package org.springblade.third.model.lalamove.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * LalaMove订单详情
 *
 * @author Tyd
 * @date 2021/09/16 16:05
 */
@NoArgsConstructor
@Data
public class LalaMoveOrderVO implements Serializable {


	/**
	 * driverId : 80031
	 * shareLink : https://share.sandbox.lalamove.com?TW100210916163153478810010064125235&lang=zh_TW&version=2&sign=70484b600e76f8154046b19df86c4f77
	 * status : COMPLETED
	 * pod : [{"toStop":1,"status":"SIGNED"}]
	 * price : {"amount":"120","currency":"NTD"}
	 */

	private String driverId;
	private String shareLink;
	private String status;
	private Price price;
	private List<Pod> pod;

	@NoArgsConstructor
	@Data
	public static class Price implements Serializable {
		/**
		 * amount : 120
		 * currency : NTD
		 */

		private String amount;
		private String currency;
	}

	@NoArgsConstructor
	@Data
	public static class Pod implements Serializable {
		/**
		 * toStop : 1
		 * status : SIGNED
		 */

		private int toStop;
		private String status;
	}
}
