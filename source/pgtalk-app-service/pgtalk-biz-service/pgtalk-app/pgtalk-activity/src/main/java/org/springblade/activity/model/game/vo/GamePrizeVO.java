package org.springblade.activity.model.game.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 遊戲獎勵
 *
 * @author Tyd
 * @date 2022-11-02 17:06
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GamePrizeVO implements Serializable {

	@ApiModelProperty("貨幣類型 -1 未中獎 0 PGP 1 PT 2 鑽石")
	private Integer currencyType;

	@ExcelProperty("數量")
	private BigDecimal amount;
}
