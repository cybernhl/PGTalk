package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 进入房间
 *
 * @author Tyd
 * @date 2021/01/16 17:18
 */
@Data
public class EnterRoomDTO implements Serializable {

    /**
     * 主播Id
     */
    @ApiModelProperty(value = "主播Id",required = true)
    private Long liveId;

    @ApiModelProperty(value = "直播间密码")
    private String roomPwd;

    @ApiModelProperty(value = "支付密码")
    private String payPwd;

}
