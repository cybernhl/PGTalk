package org.springblade.third.model.lalamove.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springblade.third.model.lalamove.vo.Deliveries;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * lalamove订单
 *
 * @author Tyd
 * @date 2021/09/17 16:51
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class LaLaMoveDeliveryOrderDTO implements Serializable {

	@ApiModelProperty(value = "服务类型ID")
	private Long serviceTypeId;

	@ApiModelProperty(value = "附加服务")
	private String specialRequests;

	@ApiModelProperty(value = "报价")
	private BigDecimal quotation;

	@ApiModelProperty(value = "货币")
	private String currency;
	@ApiModelProperty(value = "交货信息")
	private List<Deliveries> deliveries;

	@ApiModelProperty(value = "外送类型 0 即时订单 1 预约订单")
	private Integer deliveryType;

	@ApiModelProperty(value = "预约时间")
	private String scheduleTime;

	@ApiModelProperty(value = "地标拼接 - 顺序对应 最左边为收货地点,交货地点顺延", example = "上水广场-香港大学-迪士尼乐园")
	private String address;

	@ApiModelProperty("市场")
	private String market;

	@ApiModelProperty("备注")
	private String remark;

}
