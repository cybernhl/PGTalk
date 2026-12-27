package org.springblade.live.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 投資中獎紀錄
 *
 * @author Tyd
 * @date 2022-11-14 18:07
 */
@Data
public class BonusPoolInvestWinRecordVO implements Serializable {

	@ApiModelProperty("用戶ID")
	private Long userId;

	@ApiModelProperty("用戶暱稱")
	private String nickName;

	@ApiModelProperty("用戶頭像")
	private String headUrl;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "回饋數量")
	private BigDecimal repayAmount;

}
