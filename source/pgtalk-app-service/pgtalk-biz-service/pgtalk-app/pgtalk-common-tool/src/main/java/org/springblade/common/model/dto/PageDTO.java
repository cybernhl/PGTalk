package org.springblade.common.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 分页
 *
 * @author Tyd
 * @date 2021/01/20 20:49
 */
@Getter
@Setter
public class PageDTO {

    @ApiModelProperty(value = "页码", required = true)
	@NotNull
	@Min(0)
    private Integer pageNo;

    @ApiModelProperty(value = "条数", required = true)
	@NotNull
	@Min(1)
    private Integer pageSize;
}
