package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Tyd
 * @date 2021/03/22 10:18
 */
@Getter
@Setter
public class VoiceChatUserInfoVO {

    @ApiModelProperty("主播Id")
    private Long userId;
    @ApiModelProperty("是否追踪")
    private int subscribeStatus;
    @ApiModelProperty("粉丝数量")
    private int fansCount;
	@ApiModelProperty(value = "官方账号标识 0 否 1 是")
	private Integer isOfficialStar;
}
