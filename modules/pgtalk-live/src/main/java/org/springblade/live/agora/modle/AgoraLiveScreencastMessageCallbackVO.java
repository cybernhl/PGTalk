package org.springblade.live.agora.modle;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 声网投屏回调
 *
 * @author Tyd
 * @date 2021/03/26 14:54
 */
@NoArgsConstructor
@Data
public class AgoraLiveScreencastMessageCallbackVO implements Serializable {

	private Player player;
	private long lts;
	private String destroyReason;
	private String fields;

	@NoArgsConstructor
	@Data
	public static class Player implements Serializable {
		private String channelName;
		private String id;
		private String name;
		private int playTs;
	}
}
