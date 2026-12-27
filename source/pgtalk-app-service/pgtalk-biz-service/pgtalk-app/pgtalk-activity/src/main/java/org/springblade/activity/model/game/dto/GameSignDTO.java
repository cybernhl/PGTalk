package org.springblade.activity.model.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 遊戲加密
 *
 * @author Tyd
 * @date 2022-11-14 10:29
 */
@Data
public class GameSignDTO implements Serializable {

	@ApiModelProperty(value = "加密內容", example = "{\"gameId\": '遊戲ID', \"score\": '分數', \"gameTime\": '遊玩時間（秒）'}")
	private String signature;

	@ApiModelProperty(value = "隨機正整數", example = "111111")
	private String nonce;

	@ApiModelProperty(value = "時間戳", example = "1668393344")
	private Long timestamp;

	@ApiModelProperty(value = "加密秘鑰")
	private String aesKey;

}
