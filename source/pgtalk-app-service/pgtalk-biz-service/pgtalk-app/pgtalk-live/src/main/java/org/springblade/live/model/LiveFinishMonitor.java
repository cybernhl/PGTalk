package org.springblade.live.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 直播結束監聽
 *
 * @author Tyd
 * @date 2022/01/27 16:26
 */
@Data
@Accessors(chain = true)
public class LiveFinishMonitor implements Serializable {

	/**
	 * 主播
	 */
	private Long anchorId;

	/**
	 * 0 直播 1 投屏
	 */
	private Integer type;
}
