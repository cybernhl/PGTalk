package org.springblade.live.agora.modle;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 声网实时消息回调
 *
 * @author Tyd
 * @date 2021/03/26 14:54
 */
@NoArgsConstructor
@Data
public class AgoraRealTimeMessageCallbackVO implements Serializable {


	/**
	 * platform : 1
	 * account :
	 * channelName : 161674155569121907
	 * ts : 1616741563
	 * uid : 21907
	 */

	private Integer platform;
	private String account;
	private String channelName;
	private String reason;
	private Integer ts;
	private Long uid;
}
