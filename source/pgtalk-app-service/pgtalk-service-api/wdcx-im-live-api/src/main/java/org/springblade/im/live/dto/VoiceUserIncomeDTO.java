package org.springblade.im.live.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/03/27 14:14
 */
@Getter
@Setter
public class VoiceUserIncomeDTO {

	private Long userId;
	private BigDecimal yesterdayIncome;
}
