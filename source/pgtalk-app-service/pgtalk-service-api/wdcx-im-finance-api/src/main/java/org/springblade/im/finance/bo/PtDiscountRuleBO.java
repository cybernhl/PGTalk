package org.springblade.im.finance.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * PT優惠折扣規則
 *
 * @author Tyd
 * @date 2022/04/12 20:36
 */
@Data
public class PtDiscountRuleBO implements Serializable {

	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	private String beginTime;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private String finishTime;
	/**
	 * pt占比
	 */
	@ApiModelProperty(value = "pt占比")
	private Integer ptProportion;
	/**
	 * 店家占比
	 */
	@ApiModelProperty(value = "店家占比")
	private Integer businessProportion;
}
