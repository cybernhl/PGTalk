package org.springblade.finance.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.model.dto.PageDTO;

/**
 * @author Tyd
 * @date 2021/07/30 17:01
 */
@Data
public class DiamondPurchaseRecordPageDTO extends PageDTO {

	@ApiModelProperty("类型 0:加点 1：扣点")
	private Integer destType;
}
