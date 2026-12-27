package org.springblade.live.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 隨機禮物抽獎
 *
 * @author Tyd
 * @date 2022-11-08 14:17
 */
@Data
@Accessors(chain = true)
public class GiftLotteryVO implements Serializable {

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "鑽石數量")
	private BigDecimal diamond;

	@ApiModelProperty(value = "是否大獎")
	private Boolean bigPrize;

	@ApiModelProperty(value = "礼物")
	private GiftVO gift;
}
