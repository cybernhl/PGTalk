package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 直播特效
 *
 * @author Tyd
 * @date 2022/01/19 14:43
 */
@Data
public class SpecialEfficacyVO implements Serializable {

	@ApiModelProperty(value = "特效ID")
	private Long id;

	@ApiModelProperty(value = "特效名稱")
	private String specialEfficacyName;

	@ApiModelProperty(value = "縮略圖")
	private String imageUrl;

	@ApiModelProperty(value = "特效url")
	private String specialEfficacyUrl;

}
