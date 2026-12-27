package org.springblade.third.model.taxi.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 訂單取消
 *
 * @author Tyd
 * @date 2021/12/13 14:43
 */
@Data
public class OrderOperateDTO implements Serializable {

	@ApiModelProperty("訂單號")
	private String orderId;

	@ApiModelProperty("取消理由")
	private String cause;

	@ApiModelProperty("乘客是否上車 true 已上車 false 未上車")
	private boolean isNotInCar;
}
