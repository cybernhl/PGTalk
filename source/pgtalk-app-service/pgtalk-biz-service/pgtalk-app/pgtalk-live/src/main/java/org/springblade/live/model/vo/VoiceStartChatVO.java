package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Tyd
 * @date 2021/03/25 14:24
 */
@Getter
@Setter
public class VoiceStartChatVO {
    @ApiModelProperty("主播Id/用户id")
    private Long userId;
    @ApiModelProperty("聊天类型：0 文字 1 音频 2 视频")
    private Integer chatType;
}
