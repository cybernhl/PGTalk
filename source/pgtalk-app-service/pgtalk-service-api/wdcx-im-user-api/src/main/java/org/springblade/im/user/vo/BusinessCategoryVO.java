package org.springblade.im.user.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.user.entity.BusinessCategory;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "BusinessCategoryVO对象", description = "商家分類表")
public class BusinessCategoryVO extends BusinessCategory {
	private static final long serialVersionUID = 1L;
}
