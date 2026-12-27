package org.springblade.activity.model.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


/**
 * 遊戲結果
 *
 * @author Tyd
 * @date 2022-11-11 14:38
 */
@Data
public class GameResultDTO implements Serializable {

	@ApiModelProperty("遊戲ID")
	private Long gameId;

	@ApiModelProperty("分數")
	private Integer score;

	@ApiModelProperty("遊戲時長")
	private Integer gameTime;
}
