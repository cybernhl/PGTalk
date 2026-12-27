package org.springblade.im.live.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/06/10 9:56
 */
@Data
@NoArgsConstructor
public class LiveCashWithdrawalDTO {

	@ApiModelProperty(value = "类型 0 到账PGP 1 到账银行卡")
	private Integer payType;

	@ApiModelProperty(value = "数量", example = "1")
	@NotNull
	@Min(0)
	private BigDecimal amount;

	@ApiModelProperty(value = "支付密码", example = "123123")
	@NotEmpty
	private String payPwd;

	@ApiModelProperty(value = "银行信息")
	private String extendData;

	@ApiModelProperty(value = "提现类型 0 直播 1 声聊")
	private Integer withdrawType;

}
