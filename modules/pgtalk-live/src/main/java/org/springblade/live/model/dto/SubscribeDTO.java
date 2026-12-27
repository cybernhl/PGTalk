package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * 关注
 *
 * @author Tyd
 * @date 2021/01/20 10:27
 */
@Getter
@Setter
public class SubscribeDTO {

    @ApiModelProperty(value = "主播Id", required = true)
	@NotNull
    public Long liveUserId;

    @ApiModelProperty(value = "是否关注", notes = "0: 取消关注： 1：关注")
    private Integer subscribe;

    @ApiModelProperty(value = "是否接收消息", notes = "0: 不接收： 1：接收")
    private Integer receiveMsg;
}
