package org.springblade.live.model;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.im.live.entity.LiveRobotTask;

import java.io.Serializable;

/**
 * 直播機器人消息
 *
 * @author Tyd
 * @date 2022/01/27 16:26
 */
@Data
@Accessors(chain = true)
public class LiveRobotTaskMessage implements Serializable {

	/**
	 * 主播
	 */
	private Long anchorId;

	/**
	 * 直播記錄
	 */
	private Long recordId;

	/**
	 * 機器人任務
	 */
	private LiveRobotTask liveRobotTask;

	/**
	 * 停止機器人劇本
	 */
	private Boolean stopDrama = false;

}
