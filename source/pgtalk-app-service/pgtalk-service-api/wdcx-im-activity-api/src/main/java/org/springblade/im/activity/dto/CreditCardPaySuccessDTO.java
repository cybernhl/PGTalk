package org.springblade.im.activity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 信用卡支付成功
 *
 * @author Tyd
 * @date 2022/02/10 17:07
 */
@Data
public class CreditCardPaySuccessDTO implements Serializable {

	@ApiModelProperty(value = "用戶ID")
	private Long userId;

	@ApiModelProperty(value = "訂單號")
	private String orderNo;

	@ApiModelProperty(value = "折扣信息")
	private String discountInfo;

}
