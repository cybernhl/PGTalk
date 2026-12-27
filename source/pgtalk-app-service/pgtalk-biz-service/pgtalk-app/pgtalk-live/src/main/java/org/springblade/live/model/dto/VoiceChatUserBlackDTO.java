package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/05/18 18:07
 */
@Data
public class VoiceChatUserBlackDTO {

	@ApiModelProperty("声聊主播Id")
	private long voiceUserId;
}
