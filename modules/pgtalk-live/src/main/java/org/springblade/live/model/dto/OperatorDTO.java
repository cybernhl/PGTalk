package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 操作DTO
 *
 * @author Tyd
 * @date 2021/01/20 20:28
 */
@Data
public class OperatorDTO implements Serializable {

	@ApiModelProperty(value = "主播ID")
	private Long anchorId;

    @ApiModelProperty(value = "用户ID")
    private Long destId;

	@ApiModelProperty(value = "用戶類型 1 小幫手 2 主播")
	private Integer userType = 2;

    @ApiModelProperty(value = "页码")
    private Integer pageNo;

    @ApiModelProperty(value = "条数")
    private Integer pageSize;
}
