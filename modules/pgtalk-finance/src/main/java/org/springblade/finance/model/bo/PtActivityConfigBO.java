package org.springblade.finance.model.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author Tyd
 * @date 2021/09/09 10:48
 */
@Data
@Accessors(chain = true)
public class PtActivityConfigBO {

	@ApiModelProperty(value = "活动ID")
	private Long activityId;

	/**
	 * 活动状态
	 */
	@ApiModelProperty(value = "活动状态")
	private int status;

	/**
	 * pt占比
	 */
	@ApiModelProperty(value = "pt占比")
	private int ptProportion;
	/**
	 * 店家占比
	 */
	@ApiModelProperty(value = "店家占比")
	private int businessProportion;
}
