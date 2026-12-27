package org.springblade.live.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 獎金池抽獎結果
 *
 * @author Tyd
 * @date 2022-11-15 10:00
 */
@Data
@Accessors(chain = true)
public class BonusPoolLotteryVO implements Serializable {

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "鑽石數量")
	private BigDecimal diamond;

	@ApiModelProperty(value = "獎品類型 0 普通回饋 1 大贏家 -1 未中獎")
	private Integer prizeType;

	@ApiModelProperty(value = "動畫")
	private String animation;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "回饋數量")
	private BigDecimal repayAmount;
}
