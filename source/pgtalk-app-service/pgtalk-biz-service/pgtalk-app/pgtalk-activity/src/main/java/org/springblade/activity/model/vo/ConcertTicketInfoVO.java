package org.springblade.activity.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 演唱會門票信息
 *
 * @author Tyd
 * @date 2022/02/09 14:06
 */
@Data
public class ConcertTicketInfoVO implements Serializable {

	@ApiModelProperty(value = "門票ID")
	private Long ticketId;

	@ApiModelProperty(value = "門票名")
	private String ticketName;

	@ApiModelProperty(value = "票券圖標")
	private String ticketIcon;

	@ApiModelProperty(value = "門票類型 0 會員票 1 學生票 2 校外票")
	private Integer ticketType;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "售價")
	private BigDecimal price;

	@ApiModelProperty(value = "剩餘數量")
	private Integer remainNum;

	@ApiModelProperty(value = "注意事項")
	private String attentionDesc;
}
