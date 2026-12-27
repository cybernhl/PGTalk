package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 声聊图片消息
 * @author Tyd
 * @date 2021/04/07 16:24
 */
@Getter
@Setter
public class VoiceTextDTO {
    @ApiModelProperty("消息Id")
    private String msgId;
    @ApiModelProperty("对方Id")
    private Long voiceChatUserId;
    @ApiModelProperty("消息类型: 416: 文本 417 图片 418 语音")
    private Integer messageType;
    @ApiModelProperty("消息内容")
    private String content;
    @ApiModelProperty("发送时间")
    private Long sendTime;
    @ApiModelProperty("扩展字段")
    private String extra;
}
