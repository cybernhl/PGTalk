package org.springblade.finance.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * Line支付
 *
 * @author Tyd
 * @date 2021/07/09 10:49
 */
@Accessors(chain = true)
@NoArgsConstructor
@Data
public class LinePaymentRequestDTO implements Serializable {


	/**
	 * amount : 100
	 * currency : TWD
	 * orderId : MKSI_S_20180904_1000001
	 * packages : [{"id":"1","amount":100,"products":[{"id":"PEN-B-001","name":"Pen Brown","imageUrl":"https://pay-store.line.com/images/pen_brown.jpg","quantity":2,"price":50}]}]
	 * redirectUrls : {"confirmUrl":"https://pay-store.line.com/order/payment/authorize","cancelUrl":"https://pay-store.line.com/order/payment/cancel"}
	 */

	private BigDecimal amount;
	private String currency;
	private String orderId;
	private RedirectUrls redirectUrls;
	private List<Packages> packages;

	@Accessors(chain = true)
	@NoArgsConstructor
	@Data
	public static class RedirectUrls implements Serializable {
		/**
		 * confirmUrl : https://pay-store.line.com/order/payment/authorize
		 * cancelUrl : https://pay-store.line.com/order/payment/cancel
		 */

		private String confirmUrl;
		private String confirmUrlType;
		private String appPackageName;
		private String cancelUrl;
	}

	public enum ConfirmUrlType {
		CLIENT, SERVER, NONE
	}

	@Accessors(chain = true)
	@NoArgsConstructor
	@Data
	public static class Packages implements Serializable {
		/**
		 * id : 1
		 * amount : 100
		 * products : [{"id":"PEN-B-001","name":"Pen Brown","imageUrl":"https://pay-store.line.com/images/pen_brown.jpg","quantity":2,"price":50}]
		 */

		private String id;
		private String name;
		private BigDecimal amount;
		private List<Products> products;

		@Accessors(chain = true)
		@NoArgsConstructor
		@Data
		public static class Products implements Serializable {
			/**
			 * id : PEN-B-001
			 * name : Pen Brown
			 * imageUrl : https://pay-store.line.com/images/pen_brown.jpg
			 * quantity : 2
			 * price : 50
			 */

			private String id;
			private String name;
			private String imageUrl;
			private BigDecimal quantity;
			private BigDecimal price;
		}
	}
}
