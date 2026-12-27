package org.springblade.live.model.vo;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 投注金額
 *
 * @author Tyd
 * @date 2022-11-14 17:31
 */
@Data
public class BonusPoolInvestAmountInfoVO implements Serializable {

	/**
	 * 投入數量
	 */
	@ApiModelProperty(value = "投入數量")
	private Integer amount;
	/**
	 * 圖標
	 */
	@ApiModelProperty(value = "圖標")
	private String icon;
}
