package org.springblade.im.movie.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/10/22 20:24
 */
@Data
public class BuyMovieDTO {
	@ApiModelProperty(value = "選集Id")
	private Long movieSetId;
	@ApiModelProperty(value = "是否使用PT折扣 0 否 1 是")
	private Integer usePt;
	@ApiModelProperty(value = "支付密碼")
	private String payPwd;
	@ApiModelProperty("优惠券ID")
	private String couponId;
}
