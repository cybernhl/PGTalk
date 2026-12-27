package org.springblade.third.model.taxi.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.third.model.taxi.TaxiAddress;
import org.springblade.third.model.taxi.TaxiSpecOrder;

import java.io.Serializable;

/**
 * 訂單信息
 *
 * @author Tyd
 * @date 2021/12/07 14:33
 */
@Data
@Accessors(chain = true)
public class TaxiCallOrderDTO implements Serializable {

	@ApiModelProperty("乘客連絡電話")
	private String custPhone;
	@ApiModelProperty("乘客姓名")
	private String custName;
	@ApiModelProperty("乘客稱謂")
	private String custTitle;
	@ApiModelProperty("訂車種類 0 即時 1 預約")
	private String svcType;
	@ApiModelProperty("訂車數量")
	private String amount;
	@ApiModelProperty("訂車時間")
	private String bookTime;
	@ApiModelProperty("訂車地址")
	private TaxiAddress address;
	@ApiModelProperty("目的地")
	private TaxiAddress targetAddr;
	@ApiModelProperty("備註")
	private String memo;
	@ApiModelProperty("特殊需求")
	private TaxiSpecOrder SpecOrder;
}
