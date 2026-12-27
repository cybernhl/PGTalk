package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/05/18 17:28
 */
@Data
public class VoiceChatSetTopDTO {
	@ApiModelProperty(value = "主播Id")
	private long voiceUserId;
	@ApiModelProperty(value = "0 取消置顶 1 置顶")
	private int type;
}
