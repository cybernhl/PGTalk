package org.springblade.activity.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 遊戲信息
 *
 * @author Tyd
 * @date 2022-11-02 10:54
 */
@Data
@Accessors(chain = true)
public class GameInfoVO implements Serializable {

	@ApiModelProperty("遊戲ID")
	private Long gameId;

	@ApiModelProperty("標題")
	private String title;

	@ApiModelProperty(value = "封面")
	private String cover;

	@ApiModelProperty(value = "遊戲地址")
	private String gameUrl;

	@ApiModelProperty(value = "狀態 0 禁用 1 啟用")
	private Integer status;

	@ApiModelProperty(value = "加密公鑰")
	private String pkey;

	@ApiModelProperty(value = "時間戳")
	private Long timestamp;
}
