package org.springblade.im.live.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springblade.im.live.vo.AgoraMessagePayload;

import java.io.Serializable;

/**
 * 聲網消息
 *
 * @author Tyd
 * @date 2022/04/24 9:29
 */
@NoArgsConstructor
@Data
public class AgoraMessageDTO implements Serializable {


	/**
	 * channel_name : channelA
	 * enable_historical_messaging : false
	 * payload : Hello
	 */
	private String channel_name;
	private boolean enable_historical_messaging = true;
	private String payload;
}
