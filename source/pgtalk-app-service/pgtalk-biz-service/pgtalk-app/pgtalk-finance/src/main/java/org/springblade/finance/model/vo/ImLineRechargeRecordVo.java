package org.springblade.finance.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.finance.entity.ExtendData;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel("汇款对象")
public class ImLineRechargeRecordVo implements Serializable {


	/**
	 *
	 */
	private static final long serialVersionUID = -5979491239245649945L;

	@ApiModelProperty("收款信息")
	private ExtendData receiveData;

	@ApiModelProperty("银行名称")
	private String bankName;

	@ApiModelProperty("账户")
	private String account;

	@ApiModelProperty("收款人")
	private String payee;

	@ApiModelProperty("金額")
	private BigDecimal money;

	@ApiModelProperty("收款账号")
	private String flowNo;

	@ApiModelProperty("过期天数")
	private Integer expiration;

	@ApiModelProperty("过期时间")
	private String expiredTime;

	@ApiModelProperty("汇款类型")
	private String remittanceType;

	@ApiModelProperty("銀行id")
	private Long bankId;

	@ApiModelProperty("超商二维码")
	private ZxBarCodeVO barCodeVO;

	@ApiModelProperty("汇款说明")
	private String remittanceDesc;

	@ApiModelProperty("汇款ID")
	private Long remittanceId;
}
