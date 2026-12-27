package org.springblade.operation.model.vo;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 商品分類列表
 *
 * @author Tyd
 * @date 2022-11-10 10:30
 */
@Data
public class ProductCategoryListVO implements Serializable {

	@ApiModelProperty(value = "分類ID")
	private Long id;

	@ApiModelProperty(value = "分類名")
	private String name;

	@ApiModelProperty(value = "跳轉地址")
	private String linkUrl;

	@ApiModelProperty(value = "圖標")
	private String icon;

	@ApiModelProperty(value = "商品")
	private List<ProductVO> products;
}
