package org.springblade.im.live.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 直播排行榜
 *
 * @author Tyd
 * @date 2021/05/06 17:06
 */
@Data
public class LeaderboardVO implements Serializable {

	@ApiModelProperty(value = "用户Id")
	private Long userId;

	@ApiModelProperty(value = "昵称")
	private String nickName;

	@ApiModelProperty(value = "头像")
	private String headUrl;

	@ApiModelProperty(value = "金额")
	private String money;

	@ApiModelProperty(value = "0: 取消关注，1：关注")
	private Boolean isSubscribe;

	@ApiModelProperty(value = "官方账号标識")
	private Integer isOfficialStar;

	@ApiModelProperty(value = "個性簽名")
	private String sign;

	@ApiModelProperty(value = "0: 休息中，1：直播中")
	private Integer roomStatus;

	@ApiModelProperty(value = "直播状态 1：正在直播，0：已结束")
	private Integer liveStatus;

	@ApiModelProperty(value = "房间类型 0: 普通，1：密码：2：付费 3：直播帶貨 4：演唱會")
	private Integer roomType;
}
