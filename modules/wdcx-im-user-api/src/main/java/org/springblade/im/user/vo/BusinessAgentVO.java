package org.springblade.im.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.user.entity.Business;

import java.math.BigDecimal;

/**
 * 商家表视图实体类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "BusinessAgentVO对象", description = "商家表")
public class BusinessAgentVO extends Business {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("总收益")
	private BigDecimal totalIncome;

	@ApiModelProperty("登录账号")
	private String mobile;
}
