package org.springblade.im.user.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.user.entity.BusinessCategory;

/**
 * 商家分類表實體傳輸類
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BusinessCategoryDTO extends BusinessCategory {
	private static final long serialVersionUID = 1L;
}
