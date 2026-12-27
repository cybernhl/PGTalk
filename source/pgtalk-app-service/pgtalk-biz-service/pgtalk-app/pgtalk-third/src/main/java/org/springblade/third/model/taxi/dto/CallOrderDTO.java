package org.springblade.third.model.taxi.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 訂單信息
 *
 * @author Tyd
 * @date 2021/12/07 14:33
 */
@Data
@Accessors(chain = true)
public class CallOrderDTO implements Serializable {

	@ApiModelProperty("乘客連絡電話")
	private String custPhone;
	@ApiModelProperty("乘客姓名")
	private String custName;
	@ApiModelProperty("乘客稱謂")
	private String custTitle;
	@ApiModelProperty("訂車種類 0 即時 1 預約")
	private Integer svcType;
	@ApiModelProperty("訂車數量")
	private Integer amount;
	@ApiModelProperty("訂車時間")
	private String bookTime;
	@ApiModelProperty("訂車地址")
	private Address address;
	@ApiModelProperty("目的地")
	private Address targetAddress;
	@ApiModelProperty("備註")
	private String memo;

	@Data
	public class Address {
		@ApiModelProperty("緯度")
		private double latitude;
		@ApiModelProperty("經度")
		private double longitude;
		@ApiModelProperty("地址")
		private String address;
	}
}
