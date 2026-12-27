package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 直播记录
 *
 * @author Tyd
 * @date 2021/01/21 10:19
 */
@Getter
@Setter
public class LiveRecordDTO {

    @ApiModelProperty(value = "声聊记录Id", required = true, notes = "")
    private Long liveRecordId;

    @ApiModelProperty(value = "页码")
    private Integer pageNo;

    @ApiModelProperty(value = "条数")
    private Integer pageSize;
}
