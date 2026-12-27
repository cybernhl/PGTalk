package org.springblade.third.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商城分類
 *
 * @author Tyd
 * @date 2022/04/08 18:14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PgStoreProductCategoryVO implements Serializable {

	@ApiModelProperty("分類ID")
	private String id;

	@ApiModelProperty("分類名")
	private String name;

	@ApiModelProperty("分類跳轉地址")
	private String link;
}
