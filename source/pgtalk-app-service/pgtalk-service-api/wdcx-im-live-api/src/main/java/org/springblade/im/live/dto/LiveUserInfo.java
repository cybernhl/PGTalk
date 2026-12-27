package org.springblade.im.live.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/06/10 10:06
 */
@Getter
@Setter
public class LiveUserInfo {

	@ApiModelProperty(value = "用戶ID")
	private Long userId;

	@ApiModelProperty(value = "暱稱")
	private String nickname;

	@ApiModelProperty(value = "頭像")
	private String headUrl;

	@ApiModelProperty(value = "粉丝数量")
	private Integer fansCount;

	@ApiModelProperty(value = "是否關注")
	private Integer isSubscribe;

	@ApiModelProperty(value = "是否禁言 0 否 1 是")
	private Integer isMute;

	@ApiModelProperty(value = "用戶權限 0 觀眾 1 小幫手")
	private Integer userRole;

	@ApiModelProperty(value = "官方账号标识 0 否 1 是")
	private Integer isOfficialStar;

	@ApiModelProperty(value = "貢獻")
	private Long contribution;

	@ApiModelProperty(value = "分數", hidden = true)
	private BigDecimal score;

	@ApiModelProperty(value = "排名")
	private Integer rank = 0;

	@ApiModelProperty(value = "是否在线 0 否 1 是")
	private Integer online = 0;
}
