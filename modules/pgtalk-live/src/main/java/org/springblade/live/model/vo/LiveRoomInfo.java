package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/03/18 11:26
 */
@Data
@Accessors(chain = true)
public class LiveRoomInfo {

    @ApiModelProperty(value = "主播Id")
    private long userId;

    @ApiModelProperty(value = "是否结束")
    private Integer isFinish;

    @ApiModelProperty(value = "房间类型")
    private int roomType;

    @ApiModelProperty(value = "付费金额")
    private BigDecimal payMoney;

    @ApiModelProperty("是否已经付费")
    private Integer isPay;

	@ApiModelProperty(value = "是否主播")
	private Boolean isAnchor;

	@ApiModelProperty(value = "直播记录ID")
	private Long recordId;

	@ApiModelProperty(value = "開播時間")
	private String openLiveTime;

	@ApiModelProperty("小幫手上限")
	private Integer helperLimit;
}
