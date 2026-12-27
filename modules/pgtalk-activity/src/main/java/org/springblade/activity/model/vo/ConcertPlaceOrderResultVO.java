package org.springblade.activity.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 演唱會下單結果
 *
 * @author Tyd
 * @date 2022/02/09 18:53
 */
@Data
@Accessors(chain = true)
public class ConcertPlaceOrderResultVO implements Serializable {

	@ApiModelProperty(value = "活動名")
	private String activityName;

	@ApiModelProperty(value = "門票名")
	private String ticketName;

	@ApiModelProperty(value = "訂單號")
	private String orderNo;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "售價")
	private BigDecimal price;

	@ApiModelProperty(value = "商家ID")
	private Long businessId;

	@ApiModelProperty(value = "演唱會類型 0 校園演唱會 1 大型演唱會")
	private Integer type;

	@ApiModelProperty(value = "門票類型 0 會員票 1 學生票 2 校外票 3 大型演唱會門票 4 身心障礙優惠票 5 身心障礙陪同票")
	private Integer ticketType;

	@ApiModelProperty(value = "是否購買陪同票 0 否 1 是")
	private Integer accompany = 0;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "陪同票價")
	private BigDecimal accompanyPrice;

	@ApiModelProperty(value = "陪同票名")
	private String accompanyTicketName;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "總價")
	private BigDecimal totalAmount;

}
