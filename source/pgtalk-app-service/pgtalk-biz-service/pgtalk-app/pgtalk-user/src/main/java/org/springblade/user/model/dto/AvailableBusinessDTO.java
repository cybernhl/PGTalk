package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 適用店家
 *
 * @author Tyd
 * @date 2022/02/21 11:02
 */
@Data
public class AvailableBusinessDTO {

	@ApiModelProperty("用户ID集合")
	private String userIds;
}
