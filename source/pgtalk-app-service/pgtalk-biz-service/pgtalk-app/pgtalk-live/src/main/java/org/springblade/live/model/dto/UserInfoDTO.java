package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 用户信息
 *
 * @author Tyd
 * @date 2021/01/25 17:47
 */
@Data
@ApiModel
public class UserInfoDTO {

    @ApiModelProperty(value = "主播ID",required = true)
	@NotNull
    private Long liveId;

    @ApiModelProperty(value = "观众ID",required = true)
	@NotNull
    private Long userId;
}
