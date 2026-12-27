package org.springblade.third.model.taxi.dto;

import com.alibaba.fastjson.annotation.JSONField;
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
public class TaxiCallOrder implements Serializable {

	@JSONField(name = "CustPhone")
	@ApiModelProperty("乘客連絡電話")
	private String custPhone;
	@JSONField(name = "CustName")
	@ApiModelProperty("乘客姓名")
	private String custName;
	@JSONField(name = "CustTitle")
	@ApiModelProperty("乘客稱謂")
	private String custTitle;
	@JSONField(name = "SvcType")
	@ApiModelProperty("訂車種類 0 即時 1 預約")
	private Integer svcType;
	@JSONField(name = "Amount")
	@ApiModelProperty("訂車數量")
	private Integer amount;
	@JSONField(name = "BookTime")
	@ApiModelProperty("訂車時間")
	private String bookTime;
	@JSONField(name = "Address")
	@ApiModelProperty("訂車地址")
	private TaxiAddress address;
	@JSONField(name = "TargetAddr")
	@ApiModelProperty("目的地")
	private TaxiAddress targetAddr;
	@JSONField(name = "Memo")
	@ApiModelProperty("備註")
	private String memo;
	@JSONField(name = "PaidType")
	@ApiModelProperty("付款方式")
	private int paidType = 0;
	@JSONField(name = "SpecOrder")
	@ApiModelProperty("特殊需求")
	private TaxiSpecOrder specOrder;
}
