package org.springblade.im.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/07/19 16:17
 */
@Data
@Builder
public class IssuanceCategoryVO {

	@ApiModelProperty(value = "值", example = "1")
	private Integer value;
	@ApiModelProperty(value = "名称", example = "領證")
	private String name;
}
