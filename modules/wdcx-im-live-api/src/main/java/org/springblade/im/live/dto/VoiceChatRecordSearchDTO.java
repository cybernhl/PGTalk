package org.springblade.im.live.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Tyd
 * @date 2021/03/24 15:47
 */
@Getter
@Setter
public class VoiceChatRecordSearchDTO {

	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	private String startTime;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private String endTime;

	/**
	 * 主播id
	 */
	@ApiModelProperty(value = "主播id")
	private Long voiceUserId;
	/**
	 * 用户Id
	 */
	@ApiModelProperty(value = "用户Id")
	private Long userId;

	/**
	 * 主播id
	 */
	@ApiModelProperty(value = "主播昵称 ")
	private String voiceNickName;
	/**
	 * 用户Id
	 */
	@ApiModelProperty(value = "用户昵称")
	private String nickName;

	/**
	 * 0: 文字  1:语音  2: 视频
	 */
	@ApiModelProperty(value = "0: 文字 1： 语音  2: 视频")
	private Integer chatType;

	@ApiModelProperty(value = "主播")
	private List<Long> anchorIds;

	@ApiModelProperty(value = "貨幣類型 0 PGP 1 鑽石")
	private Integer currencyType;
}
