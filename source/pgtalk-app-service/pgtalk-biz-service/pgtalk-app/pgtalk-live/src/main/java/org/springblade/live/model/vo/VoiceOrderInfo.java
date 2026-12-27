package org.springblade.live.model.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/03/29 14:19
 */
@Getter
@Setter
@ToString
public class VoiceOrderInfo {

    /**
     * 价格
     */
    private BigDecimal price = BigDecimal.ZERO;

    /**
     * 免费的秒数
     */
    private int freeSeconds;

    /**
     * 收费的秒数
     */
    private int seconds;

    /**
     * 0: 免费 1： 收费  2： 余额不足
     */
    private int status;

    /**
     * 用户状态
     */
    private int userStatus;

    /**
     * 是否开启文字
     */
    private int openText;

    /**
     * 是否开启视频
     */
    private int openVideo;

    /**
     * 是否开启音频
     */
    private int openAudio;

    /**
     * 主播状态 0 离线 1 在线 2 忙碌
     */
    private int chatStatus;

	/**
	 * 总开关
	 */
	private int openVoiceChat;

    /**
     * 开启状态
     */
    private int openStatus;

    public enum Status {
        Free(0), Normal(1), BalanceNotEnough(2);

        public final int code;

        Status(int code) {
            this.code = code;
        }
    }
}
