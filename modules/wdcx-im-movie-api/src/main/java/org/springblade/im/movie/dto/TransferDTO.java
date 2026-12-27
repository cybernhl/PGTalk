package org.springblade.im.movie.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/10/23 10:21
 */
@Accessors(chain = true)
@Data
public class TransferDTO {
	private Long userId;
	private long destId;
	private String payPwd;
	private BigDecimal amount;
	private Integer usePt;
}
