package org.springblade.third.model.taxi.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 訂單基礎信息
 *
 * @author Tyd
 * @date 2021/12/07 14:33
 */
@Data
@Accessors(chain = true)
public class ExTaxiCallOrder extends TaxiCallOrder implements Serializable {

	@ApiModelProperty("車型 1 舒適型 2 豪華型 3 商務型")
	private Integer CarType;
	@ApiModelProperty("計價倍率")
	private Integer Rate;
}
