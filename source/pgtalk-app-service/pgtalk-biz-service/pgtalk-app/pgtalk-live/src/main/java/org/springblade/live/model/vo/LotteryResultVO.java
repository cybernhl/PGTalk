package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * 抽獎結果
 *
 * @author Tyd
 * @date 2022-11-08 14:35
 */
@Data
@AllArgsConstructor
public class LotteryResultVO implements Serializable {

	@ApiModelProperty("獎品ID")
	private Long prizeId;

	@ApiModelProperty("是否大獎")
	private Boolean bigPrize;
}
