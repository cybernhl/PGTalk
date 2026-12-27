package org.springblade.third.model.taxi.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.third.model.taxi.TaxiSpecOrder;

import java.io.Serializable;

/**
 * 估價
 *
 * @author Tyd
 * @date 2021/12/08 19:41
 */
@Data
public class TaxiYellowEstimatedFareDTO implements Serializable {

	@ApiModelProperty("預計搭車時間")
	private String time;

	@ApiModelProperty("任務類型 0 小黃 1 微搬家")
	private Integer mode;

	@ApiModelProperty("車型 0 全部 1 舒適型 2 豪華型 3 商務型")
	private Integer carType;

	@ApiModelProperty("特殊需求")
	private TaxiSpecOrder specOrder;

	@ApiModelProperty("上車縣市代碼")
	private Integer cityID;

	@ApiModelProperty("上車地址")
	private String onAddress;

	@ApiModelProperty("下車地址")
	private String offAddress;
}
