package org.springblade.im.live.constant;

/**
 * 声网常量
 *
 * @author Tyd
 * @date 2021/06/28 11:10
 */
public class AgoraConstant {

	public static final String VOICE_VIDEO = "VoiceVideo_";
	public static final String VOICE_CHAT = "VoiceChat_";
	public static final String LIVE = "Live_";

	public static final String DETECT_YELLOW = "21500";
	public static final String LIVE_MONITOR = "21501";
	public static final String LIVE_SCREEN = "21502";
	public static final String CLOUD_RECORDING = "21503";

	public static boolean isSkip(String userId) {
		return userId.equals(DETECT_YELLOW) || userId.equals(LIVE_MONITOR) || userId.equals(LIVE_SCREEN) || userId.equals(CLOUD_RECORDING);
	}
}
