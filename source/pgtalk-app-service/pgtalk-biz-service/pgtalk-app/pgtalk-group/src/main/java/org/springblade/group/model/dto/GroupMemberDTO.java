package org.springblade.group.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.common.model.dto.PageDTO;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * @author Tyd
 * @date 2021/07/08 15:39
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GroupMemberDTO extends PageDTO {

	@ApiModelProperty(value = "群Id", required = true)
	@NotNull
	@Min(1)
	private Integer groupId;
}
