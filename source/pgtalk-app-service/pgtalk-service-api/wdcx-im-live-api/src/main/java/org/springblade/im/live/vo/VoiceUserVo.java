package org.springblade.im.live.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Tyd
 * @date 2021/03/18 18:14
 */
@Getter
@Setter
public class VoiceUserVo {
    @ApiModelProperty("记录id")
    private String id;
    @ApiModelProperty("用户Id")
    private long userId;
    @ApiModelProperty("头像")
    private String headUrl;
    @ApiModelProperty("昵称")
    private String nickName;
    @ApiModelProperty("角标")
    private int msgCount;
    @ApiModelProperty("最新的消息")
    private String lastMsg;
    @ApiModelProperty("最后更新时间")
    private String lastTime;
}
