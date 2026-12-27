package org.springblade.im.finance.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 交易DTO
 *
 * @author Tyd
 * @date 2021/06/16 10:00
 */
@Data
public class TransactionDTO implements Serializable {

	@ApiModelProperty("用戶ID")
	private Long userId;

	@ApiModelProperty("對方ID")
	private Long destId;

	@ApiModelProperty("金額")
	private BigDecimal amount;

	@ApiModelProperty("對方金額")
	private BigDecimal destAmount;

	@ApiModelProperty("來源方交易類型")
	private Integer fromMoneyType;

	@ApiModelProperty("目標方交易類型")
	private Integer destMoneyType;

	@ApiModelProperty("來源方資金屬性 1 加點 -1 扣點")
	private Integer fromMoneyDirect;

	@ApiModelProperty("來源方資金屬性 1 加點 -1 扣點")
	private Integer destMoneyDirect;

	@ApiModelProperty("來源方資金類型")
	private Integer fromWalletType;

	@ApiModelProperty("來源方資金類型")
	private Integer destWalletType;

	@ApiModelProperty("內容")
	private String content;

	@ApiModelProperty("備註")
	private String remark;

	@ApiModelProperty("關聯ID")
	private String recordId;

}
