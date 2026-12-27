package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 消息
 *
 * @author Tyd
 * @date 2020/08/11 14:13
 */
@Data
public class ChatMessageDTO implements Serializable {

    @ApiModelProperty("发送者")
    private Long fromId;

    @ApiModelProperty("接收者")
    private Long destId;

    @ApiModelProperty("消息分类 1 个人 2 群聊")
    private Integer fromType;

    @ApiModelProperty("内容")
    private String content;

    @ApiModelProperty("设备类型 1 安卓 2 ios")
    private Integer devType;

    @ApiModelProperty("消息类型 1 文本 2 图片")
    private Integer messageType;

}
