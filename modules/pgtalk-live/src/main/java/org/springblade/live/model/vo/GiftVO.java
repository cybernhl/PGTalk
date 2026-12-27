package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 禮物
 *
 * @author Tyd
 * @date 2022-11-08 14:14
 */
@Data
public class GiftVO implements Serializable {

	@ApiModelProperty(value = "礼物ID")
	private Long id;
	@ApiModelProperty(value = "礼物名称")
	private String name;
	@ApiModelProperty(value = "价值")
	private BigDecimal price;
	@ApiModelProperty(value = "礼物图标")
	private String icon;
	@ApiModelProperty(value = "礼物类型 0 普通礼物 1 全屏礼物")
	private String giftType;
	@ApiModelProperty(value = "动画类型 0 GIF 1 SVGA")
	private String animationType;
	@ApiModelProperty(value = "动画")
	private String animation;
	@ApiModelProperty(value = "货币类型 0 PGP 1 钻石")
	private Integer currencyType;
}
