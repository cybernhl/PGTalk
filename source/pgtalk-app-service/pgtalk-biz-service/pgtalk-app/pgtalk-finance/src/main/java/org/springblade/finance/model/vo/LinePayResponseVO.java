package org.springblade.finance.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * linePay响应
 *
 * @author Tyd
 * @date 2021/07/14 14:30
 */
@NoArgsConstructor
@Data
public class LinePayResponseVO {

	/**
	 * returnCode : 0000
	 * returnMessage : OK
	 * info : {"orderId":"MKSI_M_20180904_1000001","transactionId":2018082512345678910,"payInfo":[{"method":"BALANCE","amount":900},{"method":"DISCOUNT","amount":100}]}
	 */

	private String returnCode;
	private String returnMessage;
	private Info info;

	public static final String SUCCESS = "0000";

	public boolean isSuccess() {
		return SUCCESS.equals(this.returnCode);
	}

	public boolean isNotSuccess() {
		return !isSuccess();
	}

	@NoArgsConstructor
	@Data
	public static class Info implements Serializable {
		/**
		 * orderId : MKSI_M_20180904_1000001
		 * transactionId : 2018082512345678910
		 * payInfo : [{"method":"BALANCE","amount":900},{"method":"DISCOUNT","amount":100}]
		 */

		private String orderId;
		private String transactionId;
		private String paymentAccessToken;
		private PaymentUrl paymentUrl;
		private List<PayInfo> payInfo;

		@NoArgsConstructor
		@Data
		public static class PaymentUrl implements Serializable {
			private String app;
			private String web;
		}

		@NoArgsConstructor
		@Data
		public static class PayInfo implements Serializable {
			/**
			 * method : BALANCE
			 * amount : 900
			 */

			private String method;
			private BigDecimal amount;
		}
	}
}
