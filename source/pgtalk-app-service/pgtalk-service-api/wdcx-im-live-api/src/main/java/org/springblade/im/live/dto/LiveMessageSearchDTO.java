package org.springblade.im.live.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 直播聊天搜索
 *
 * @author Tyd
 * @date 2021/04/15 14:11
 */
@Data
public class LiveMessageSearchDTO implements Serializable {

	@ApiModelProperty("主播ID")
	private Long anchorId = 0L;

	@ApiModelProperty("記錄ID")
	private Long recordId = 0L;

    @ApiModelProperty("搜索关键字")
    private String keyword;

    @ApiModelProperty(value = "页码", example = "1")
    private Integer pageNo = 1;

    @ApiModelProperty(value = "每页显示条数", example = "20")
    private Integer pageSize = 20;

	@ApiModelProperty("開始時間")
	private Long beginTime = 0L;

	@ApiModelProperty("結束時間")
	private Long endTime = 0L;
}
