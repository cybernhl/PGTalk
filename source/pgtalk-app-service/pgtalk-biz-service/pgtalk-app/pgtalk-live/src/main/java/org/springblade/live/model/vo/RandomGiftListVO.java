package org.springblade.live.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 隨機禮物列表
 *
 * @author Tyd
 * @date 2022-11-07 .
 */
@Data
public class RandomGiftListVO implements Serializable {

	@ApiModelProperty(value = "礼物ID")
	private Long id;

	@ApiModelProperty(value = "礼物名称")
	private String name;

	@ApiModelProperty(value = "礼物图标")
	private String icon;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "礼物價值")
	private BigDecimal price;

	@ApiModelProperty(value = "排序")
	private Integer sort;

	@ApiModelProperty(value = "最後中獎用戶")
	private UserInfo lastWinUser;

	@ApiModelProperty(value = "最後中獎主播")
	private UserInfo lastWinAnchor;

	@ApiModelProperty(value = "中獎時間(毫秒)")
	private Long lastWinTime;

	@ApiModelProperty(value = "特獎")
	private BigPrizeInfo bigPrize;

	@Data
	@AllArgsConstructor
	public static class UserInfo implements Serializable {

		@ApiModelProperty("用戶ID")
		private Long userId;

		@ApiModelProperty("用戶暱稱")
		private String nickName;

		@ApiModelProperty("用戶頭像")
		private String headUrl;
	}

	@Data
	@AllArgsConstructor
	public static class BigPrizeInfo implements Serializable {

		@ApiModelProperty("獎品ID")
		private Long prizeId;

		@ApiModelProperty("獎品名")
		private String prizeName;

		@JsonSerialize(using = BigDecimalToStringSerialize.class)
		@ApiModelProperty(value = "獎品價值")
		private BigDecimal prizePrice;
	}
}
