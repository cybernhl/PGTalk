package org.springblade.im.operation.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.operation.entity.IndexQuickFeaturesCategory;

/**
 * 首頁快捷功能分類表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "IndexQuickFeaturesCategoryVO對象", description = "首頁快捷功能分類表")
public class IndexQuickFeaturesCategoryVO extends IndexQuickFeaturesCategory {
	private static final long serialVersionUID = 1L;
}
