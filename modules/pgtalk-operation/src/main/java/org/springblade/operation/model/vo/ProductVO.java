package org.springblade.operation.model.vo;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品分類列表
 *
 * @author Tyd
 * @date 2022-11-10 10:30
 */
@Data
public class ProductVO implements Serializable {

	@ApiModelProperty(value = "商品ID")
	private Long id;

	@ApiModelProperty(value = "商品名")
	private String name;

	@ApiModelProperty(value = "跳轉地址")
	private String linkUrl;

	@ApiModelProperty(value = "圖標")
	private String icon;


}
