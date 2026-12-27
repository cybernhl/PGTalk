package org.springblade.third.model.taxi;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 地址
 *
 * @author Tyd
 * @date 2021/12/07 11:53
 */
@NoArgsConstructor
@Data
@Accessors(chain = true)
public class TaxiAddress implements Serializable {

	/**
	 * City : 新北市
	 * Distrcit : 三重區
	 * Road : 重新路
	 * Section : 一段
	 * Lane : null
	 * Alley : null
	 * No : 1 號
	 * Lat : 25.06442
	 * Lng : 121.503654
	 */
	@ApiModelProperty("緯度")
	private double Lat;
	@ApiModelProperty("經度")
	private double Lng;
	@ApiModelProperty("是否為模糊地址叫車")
	private boolean IsFuzzy = true;
	@ApiModelProperty("地址")
	private String FuzzyAddr;
}
