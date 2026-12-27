package org.springblade.im.live.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author Tyd
 * @date 2021/05/24 17:18
 */
@Data
@Accessors(chain = true)
public class CreateVoiceChatUserDTO {
	private long userId;
}
