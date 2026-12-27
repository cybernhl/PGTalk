package org.springblade.im.live.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Tyd
 * @date 2021/05/08 15:50
 */
@Getter
@Setter
public class LiveWithdrawListVO {
	private BigDecimal amount;
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;
	private Integer status;
	private String orderNumber;
	private Integer currencyType;
}
