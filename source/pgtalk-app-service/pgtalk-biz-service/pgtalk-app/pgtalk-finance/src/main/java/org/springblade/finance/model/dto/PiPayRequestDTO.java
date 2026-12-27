package org.springblade.finance.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * PiPay请求
 *
 * @author Tyd
 * @date 2021/09/09 14:12
 */
@Accessors(chain = true)
@NoArgsConstructor
@Data
public class PiPayRequestDTO {


	/**
	 * order_id : A12345
	 * pay_type : ["CARD","ATM"]
	 * amount : 1000
	 * return_url : https://www.ruten.com.tw/return
	 * items : [{"name":"商品 1","url":"http://www.ruten.com.tw/produc1"},{"name":"商品 2","url":"http://www.ruten.com.tw/produc2"}]
	 * atm_info : {"expire_days":3}
	 */

	private String order_id;
	private Integer amount;
	private String return_url;
	private String fail_return_url;
	private String notify_url;
	private List<String> pay_type;
	private List<Items> items;

	@Accessors(chain = true)
	@NoArgsConstructor
	@Data
	public static class Items implements Serializable {
		/**
		 * name : 商品 1
		 * url : http://www.ruten.com.tw/produc1
		 */

		private String name;
		private String url;
	}
}
