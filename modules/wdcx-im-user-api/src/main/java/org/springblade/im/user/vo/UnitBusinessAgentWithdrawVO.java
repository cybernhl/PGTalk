package org.springblade.im.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Tyd
 * @date 2021/09/11 16:12
 */

@Data
@ApiModel(description = "统一商家结算")
public class UnitBusinessAgentWithdrawVO {

	@ApiModelProperty("結算單號")
	private Long id;

	@ApiModelProperty("结账方式 0 转到PGP 1 转到银行卡")
	private Integer payType;

	@ApiModelProperty(value = "结算类型 1 每周 2 每半月 3 每月")
	private Integer checkoutPeriod;

	@ApiModelProperty("店家ID")
	private Long userId;

	@ApiModelProperty("店家名稱")
	private String nickName;

	@ApiModelProperty("結賬時間")
	private LocalDateTime completeTime;

	@ApiModelProperty("結賬金額")
	private BigDecimal amount;

	@ApiModelProperty("狀態")
	private Integer status;

	@ApiModelProperty("創建時間")
	private LocalDateTime createTime;

	@ApiModelProperty("修改時間")
	private LocalDateTime updateTime;
}
