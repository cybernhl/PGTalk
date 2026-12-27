package org.springblade.user.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家分類
 *
 * @author Tyd
 * @date 2022/04/11 16:07
 */
@Data
public class BusinessCategoryInfoVO implements Serializable {

	@ApiModelProperty("分類id")
	private Long cateId;

	@ApiModelProperty("分類名")
	private String cateName;
}
