package org.springblade.creditcard.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 永丰订单详情
 *
 * @author Tyd
 * @date 2021/08/25 11:15
 */
@Data
@Accessors(chain = true)
public class SinopacOrderVO implements Serializable {

	private String responseCode;
	private String responseMsg;
	private String approveCode;
	private String execute;
	private String transCode;
	private String pan;
	private String oid;
	private String transAmt;
	private String transDate;
	private String transTime;

	public boolean isSettlementProcessSuccess() {
		return this.execute.equals("Y") && this.transCode.equals("02");
	}

	public boolean isAuthSuccess() {
		return this.execute.equals("Y") && this.transCode.equals("00");
	}

	public boolean isSettlementProcessPending() {
		return this.execute.equals("N") && this.transCode.equals("02");
	}

	public boolean isSuccess() {
		return this.responseCode.equals("00");
	}
}
