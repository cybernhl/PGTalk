package org.springblade.im.finance.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * linepay退款
 *
 * @author Tyd
 * @date 2021/08/07 10:58
 */
@Data
public class LinePayRefundDTO implements Serializable {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty("汇款ID")
	private Long remittanceId;

	@ApiModelProperty("备注")
	private String remark;
}
