package org.springblade.live.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 直播機器人任務
 *
 * @author Tyd
 * @date 2022/04/24 14:30
 */
@Data
public class LiveRobotTaskRule implements Serializable {

	@ApiModelProperty("消息類型 0 進入直播間 1 點讚 2 發文 3 退出直播間")
	private Integer messageType;

	@ApiModelProperty("最小時間")
	private Integer minTime;

	@ApiModelProperty("最大時間")
	private Integer maxTime;

	@ApiModelProperty("發文內容")
	private String content;
}
