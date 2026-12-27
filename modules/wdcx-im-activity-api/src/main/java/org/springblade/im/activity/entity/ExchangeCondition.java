package org.springblade.im.activity.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 兌換條件
 *
 * @author Tyd
 * @date 2020/5/9 11:26
 */
@Data
public class ExchangeCondition implements Serializable {

	@ApiModelProperty("兌換條件")
	private List<Prize> prizes;

	@Data
	@NoArgsConstructor
	public static class Prize {

		@ApiModelProperty("活動獎品id")
		private Integer prize;

		@ApiModelProperty("數量")
		private Integer amount;

	}

}
