package org.springblade.activity.model.game.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 遊戲分數區間
 *
 * @author Tyd
 * @date 2022-11-11 15:02
 */
@Data
@Accessors(chain = true)
public class GameScoreVO implements Serializable {

	@ApiModelProperty("最低分數")
	private Integer minScore;

	@ApiModelProperty("最高分數")
	private Integer maxScore;

	@ApiModelProperty("獎品ID")
	private Long prizeId;
}
