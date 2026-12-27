package org.springblade.finance.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.im.finance.entity.DiamondPurchaseProduct;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Tyd
 * @date 2021/06/22 18:12
 */
@Data
@Accessors(chain = true)
@ApiModel
public class ProductListVO {

	@ApiModelProperty(value = "产品列表")
	private List<DiamondPurchaseProduct> diamondPurchaseProductList;

	@ApiModelProperty(value = "钻石余额")
	private BigDecimal remainDiamonds;

	@ApiModelProperty(value = "PGP余额")
	private BigDecimal remainPGP;

	@ApiModelProperty(value = "PT余额")
	private BigDecimal remainPT;

	@ApiModelProperty(value = "活動標題")
	private String title;
}
