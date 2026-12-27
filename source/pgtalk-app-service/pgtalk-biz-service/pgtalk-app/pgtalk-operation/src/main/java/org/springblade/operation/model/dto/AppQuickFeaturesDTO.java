package org.springblade.operation.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springblade.im.operation.entity.IndexQuickFeatures;

import java.io.Serializable;
import java.util.List;

/**
 * 首頁實體類傳輸
 */
@Accessors(chain = true)
@NoArgsConstructor
@Data
public class AppQuickFeaturesDTO implements Serializable {

	@ApiModelProperty(value = "分類名稱")
	private String cateName;

	@ApiModelProperty(value = "全部服務分類")
	private List<IndexQuickFeatures> ministryCateList;
}
