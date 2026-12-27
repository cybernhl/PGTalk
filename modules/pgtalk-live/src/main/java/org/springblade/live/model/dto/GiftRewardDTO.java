package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 礼物打赏
 *
 * @author Tyd
 * @date 2021/01/16 17:09
 */
@Data
@ApiModel
public class  GiftRewardDTO implements Serializable {

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty(value = "主播id",required = true)
	@NotNull
    private Long anchorId;

    @ApiModelProperty(value = "礼物id",required = true)
	@NotNull
    private Long giftId;

    @ApiModelProperty(value = "数量",required = true)
	@Min(value = 1)
	@NotNull
    private Integer quantity;

    @ApiModelProperty(value = "直播记录id",required = true)
	@NotNull
    private Long liveRecordId;

    @ApiModelProperty(value = "货币类型 0 PGP 1 钻石")
    private Integer currencyType;
}
