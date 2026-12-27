package org.springblade.third.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 付款碼信息
 *
 * @author Tyd
 * @date 2022-10-14 15:03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCodeInfo implements Serializable {

	@ApiModelProperty(value = "付款碼")
	private String paymentCode;

	@ApiModelProperty(value = "自動使用優惠折扣 0 否 1 是")
	private Integer autoUseDiscount;

	@ApiModelProperty(value = "過期時間（秒）")
	private Long expiration;
}
