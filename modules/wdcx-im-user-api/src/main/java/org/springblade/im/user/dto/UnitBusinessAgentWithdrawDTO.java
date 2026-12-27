package org.springblade.im.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.user.vo.UnitBusinessAgentWithdrawVO;

/**
 * @author Tyd
 * @date 2021/09/11 16:12
 */

@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "统一提现")
public class UnitBusinessAgentWithdrawDTO extends UnitBusinessAgentWithdrawVO {

	@ApiModelProperty("开始时间")
	private String startTime;

	@ApiModelProperty("结束时间")
	private String endTime;

	@ApiModelProperty(value = "结账方式 0 獨立結算 1 統一結算")
	private Integer checkoutMode;

}
