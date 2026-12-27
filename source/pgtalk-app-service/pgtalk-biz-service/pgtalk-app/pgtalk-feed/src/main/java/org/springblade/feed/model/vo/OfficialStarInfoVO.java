package org.springblade.feed.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * 官方標識
 *
 * @author Tyd
 * @date 2022-12-01 15:25
 */
@Data
@AllArgsConstructor
public class OfficialStarInfoVO implements Serializable {

	@ApiModelProperty(value = "標識名")
	private String starName;
	/**
	 * 標識圖標
	 */
	@ApiModelProperty(value = "標識圖標")
	private String starIcon;
}
