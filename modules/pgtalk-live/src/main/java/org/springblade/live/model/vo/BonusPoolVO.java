package org.springblade.live.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 獎金池信息
 *
 * @author Tyd
 * @date 2022-11-14 17:43
 */
@Data
@Accessors(chain = true)
public class BonusPoolVO implements Serializable {

	@ApiModelProperty("標題")
	private String title;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("獎金")
	private BigDecimal bonus;

	@ApiModelProperty("圖標")
	private String icon;

	@ApiModelProperty("狀態 0 禁用 1 啟用")
	private Integer status;
}
