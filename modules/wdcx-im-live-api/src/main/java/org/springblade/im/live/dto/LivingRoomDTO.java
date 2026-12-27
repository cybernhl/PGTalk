package org.springblade.im.live.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 直播列表
 *
 * @author Tyd
 * @date 2021/01/20 10:20
 */
@Getter
@Setter
public class LivingRoomDTO {

    @ApiModelProperty(value = "直播类型id", required = true)
    private Long liveClassifyId;

    @ApiModelProperty(value = "页码")
    private Integer pageNo;

    @ApiModelProperty(value = "条数")
    private Integer pageSize;

	@ApiModelProperty(value = "房间状态 1：直播中 0：休息中", required = false)
	private Integer roomStatus;
}
