package org.springblade.coupon.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 有效期規則
 *
 * @author Tyd
 * @date 2022/02/16 16:22
 */
@Data
@Accessors(chain = true)
public class Expiration {

	@ApiModelProperty("有效期（天）")
	private Integer period;

	@ApiModelProperty("開始時間")
	private LocalDateTime beginTime;

	@ApiModelProperty("過期時間")
	private LocalDateTime expiredTime;
}
