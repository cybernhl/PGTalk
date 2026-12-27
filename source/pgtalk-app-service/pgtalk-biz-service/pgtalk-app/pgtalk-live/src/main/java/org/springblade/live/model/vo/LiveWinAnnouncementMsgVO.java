package org.springblade.live.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 中獎公告消息
 *
 * @author Tyd
 * @date 2022-11-09 17:30
 */
@Data
@Accessors(chain = true)
public class LiveWinAnnouncementMsgVO implements Serializable {

	@ApiModelProperty(value = "用戶信息")
	private UserInfo user;

	@ApiModelProperty(value = "主播信息")
	private UserInfo anchor;

	@ApiModelProperty(value = "中獎時間")
	private LocalDateTime winTime;

	@ApiModelProperty(value = "獎品名")
	private String prizeName;

	@ApiModelProperty(value = "獎品類型 0 隨機禮物 1 獎金池")
	private Integer prizeType;

	@ApiModelProperty("是否大獎")
	private Boolean bigPrize;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("數量")
	private BigDecimal amount;

	@ApiModelProperty(value = "顯示時間")
	private Long showSeconds;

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

}
