package org.springblade.live.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 直播機器人消息
 *
 * @author Tyd
 * @date 2022/01/27 16:26
 */
@Data
@Accessors(chain = true)
public class LiveRobotMessage implements Serializable {

	/**
	 * 主播
	 */
	private Long anchorId;

	/**
	 * 直播記錄
	 */
	private Long recordId;

	/**
	 * 消息類型 0 進入直播間 1 點讚 2 發文 3 退出直播間
	 */
	private Integer messageType;

	/**
	 * 機器人ID
	 */
	private Long userId;

	/**
	 * 機器人名
	 */
	private String userName;

	/**
	 * 機器人頭像
	 */
	private String headUrl;

	/**
	 * 發文內容
	 */
	private String content;
}
