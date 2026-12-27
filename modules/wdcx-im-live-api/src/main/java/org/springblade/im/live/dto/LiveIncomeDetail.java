package org.springblade.im.live.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/06/22 19:48
 */
@ApiModel(value = "收益详情")
@Data
public class LiveIncomeDetail {

	@ApiModelProperty(value = "提现类型 0 直播 1 声聊")
	private Integer withdrawType = 0;

	@ApiModelProperty(value = "貨幣類型 0： pgp 1 钻石")
	private Integer currencyType;
}
