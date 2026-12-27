package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 主播开播
 *
 * @author Tyd
 * @date 2021/01/16 17:18
 */
@Data
public class StartLiveRoomDTO implements Serializable {

    @ApiModelProperty(value = "房间类型 0: 普通，1：密码：2：付费, 3：购物", required = true)
    private Integer roomType;

    @ApiModelProperty(value = "直播类型id", required = true)
    private Integer liveClassifyId;

    @ApiModelProperty(value = "费用",notes = "当roomType=2时")
    private BigDecimal payMoney;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "直播封面", required = true)
    private String bgImg;

	@ApiModelProperty(value = "封面缩略图")
	private String coverThumbnail;

    @ApiModelProperty(value = "房间密码", required = true)
    private String roomPwd;

    @ApiModelProperty(value = "购买地址")
    private String buyUrl;

    @ApiModelProperty(value = "商品封面")
    private String goodImg;

	@ApiModelProperty(value = "演唱會ID")
	private Long concertId = 0L;

	@ApiModelProperty(value = "演唱會場次ID")
	private Long scheduleId = 0L;
}
