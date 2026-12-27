package org.springblade.finance.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * PiPay订单详情
 *
 * @author Tyd
 * @date 2021/09/09 17:04
 */
@NoArgsConstructor
@Data
public class PiPayOrderInfoVO implements Serializable {


	/**
	 * pay_date : 20210909160809
	 * amount : 1
	 * available_date : 20210915000000
	 * platform_amount : 0
	 * pp_fee : 1
	 * actual_pay_date : 20210909160809
	 * trade_amount : 1
	 * pay_type : CARD
	 * payment_info : {"pp_fee":1,"rate":0.02,"installment":"1","card_last_number":"0527"}
	 * create_date : 20210909160727
	 * order_id : 5
	 * items : [{"name":"测试","url":"http://fubishi.oss-accelerate.aliyuncs.com/pgtalk/upload/20200508/1588943844020_01bd25a355db297d9e149ec659190a42.jpg"}]
	 * status : S
	 */

	private String pay_date;
	private String amount;
	private String available_date;
	private Integer platform_amount;
	private Integer pp_fee;
	private String actual_pay_date;
	private Integer trade_amount;
	private String pay_type;
	private PaymentInfo payment_info;
	private String create_date;
	private String order_id;
	private String status;
	private List<Items> items;

	@NoArgsConstructor
	@Data
	public static class PaymentInfo implements Serializable {
		/**
		 * pp_fee : 1
		 * rate : 0.02
		 * installment : 1
		 * card_last_number : 0527
		 */

		private Integer pp_fee;
		private Double rate;
		private String installment;
		private String card_last_number;
	}

	@NoArgsConstructor
	@Data
	public static class Items implements Serializable {
		/**
		 * name : 测试
		 * url : http://fubishi.oss-accelerate.aliyuncs.com/pgtalk/upload/20200508/1588943844020_01bd25a355db297d9e149ec659190a42.jpg
		 */

		private String name;
		private String url;
	}
}
