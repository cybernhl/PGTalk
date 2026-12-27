package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 关注主播
 *
 * @author Tyd
 * @date 2021/01/21 15:59
 */
@Getter
@Setter
public class SubscribeLiveDTO {

    @ApiModelProperty(value = "是否正在直播")
    private Integer liveStatus;
}
