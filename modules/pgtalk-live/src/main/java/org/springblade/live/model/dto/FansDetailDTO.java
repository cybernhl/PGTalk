package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * 粉丝列表
 *
 * @author Tyd
 * @date 2021/01/20 10:37
 */
@Getter
@Setter
public class FansDetailDTO {

    @ApiModelProperty(value = "用户ID",required = true)
	@NotNull
    private Long userId;

}
