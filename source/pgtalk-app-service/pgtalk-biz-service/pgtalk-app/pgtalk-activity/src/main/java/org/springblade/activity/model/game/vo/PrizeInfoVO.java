package org.springblade.activity.model.game.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 獎品信息
 *
 * @author Tyd
 * @date 2022-11-11 15:38 
 */
@Data
@AllArgsConstructor
public class PrizeInfoVO implements Serializable {

	@ApiModelProperty("獎品名")
	private String prizeName;

	@ApiModelProperty("獎品信息")
	private List<RewardInfo> rewards;
}
