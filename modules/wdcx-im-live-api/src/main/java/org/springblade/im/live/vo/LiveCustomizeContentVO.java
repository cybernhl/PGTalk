package org.springblade.im.live.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 直播自定義內容
 *
 * @author Tyd
 * @date 2022/03/07 16:26
 */
@Data
@Accessors(chain = true)
public class LiveCustomizeContentVO implements Serializable {

	@ApiModelProperty(value = "主播ID")
	private Long anchorId;

	@ApiModelProperty(value = "主播名")
	private String name;

	@ApiModelProperty(value = "頭像")
	private String avatar;

	@ApiModelProperty(value = "簽名")
	private String sign;

	@ApiModelProperty(value = "0: 取消关注，1：关注")
	private Boolean isSubscribe;

	@ApiModelProperty(value = "0: 休息中，1：直播中")
	private Integer roomStatus;

	@ApiModelProperty(value = "排序")
	private Integer sort;

	@ApiModelProperty(value = "直播状态 1：正在直播，0：已结束")
	private Integer liveStatus;

	@ApiModelProperty(value = "房间类型 0: 普通，1：密码：2：付费 3：直播帶貨 4：演唱會")
	private Integer roomType;
}
